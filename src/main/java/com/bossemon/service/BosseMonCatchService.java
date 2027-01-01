package com.bossemon.service;

import com.bossemon.logic.CatchCalculator;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;
import com.bossemon.util.NotificationsPrinterUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Item;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.client.eventbus.EventBus;

import javax.inject.Inject;

@Slf4j
public class BosseMonCatchService
{
	private EquipmentService equipmentService;
	private CatchCalculator catchCalculator;
	private ExperienceConverterService experienceConverterService;
	private FragmentConverterService fragmentConverterService;
	private NotificationsPrinterUtil notificationsPrinter;

	// For output
	@Getter
	int previousRoll;

	@Getter
	double previousChance;

	public BosseMonCatchService(EquipmentService equipmentService, NotificationsPrinterUtil notificationsPrinter)
	{
		this.equipmentService = equipmentService;
		this.catchCalculator = new CatchCalculator();
		this.experienceConverterService = new ExperienceConverterService();
		this.fragmentConverterService = new FragmentConverterService();
		this.notificationsPrinter = notificationsPrinter;
		log.debug("BosseMon: BosseMonCatchService loaded!");
	}

	public boolean catchBosseMon(PlayerCollection playerCollection, WildBosseMon wildBosseMon, Item equippedMainHand)
	{
		boolean caughtSuccess = attemptCatch(wildBosseMon, equippedMainHand);

		if (caughtSuccess)
		{
			notificationsPrinter.printSuccessRoll();
			bosseMonCaught(playerCollection, wildBosseMon);
		} else
		{
			notificationsPrinter.printFailedRoll();
		}

		return caughtSuccess;
	}

	public boolean attemptCatch(WildBosseMon wildBosseMon, Item equippedMainHand)
	{
		int weaponModifier = equipmentService.calculateWeaponModifier(equippedMainHand, wildBosseMon);
		int roll = catchCalculator.roll();
		double chance = catchCalculator.calculateChance(wildBosseMon.getCombatLevel(), weaponModifier);

		notificationsPrinter.printRoll(roll, chance);

		return chance >= roll;
	}

	private void bosseMonCaught(PlayerCollection playerCollection, WildBosseMon wildBosseMon)
	{
		boolean bosseMonInCollection = playerCollection.checkIfBosseMonInCollection(wildBosseMon) != null;

		if (!bosseMonInCollection)
		{
			CollectedBosseMon newCollectedBosseMon = new CollectedBosseMon(wildBosseMon, 1, 0, 100);
			playerCollection.addBosseMonToCollection(newCollectedBosseMon);
			notificationsPrinter.printCaught(wildBosseMon.getName());
		}

		else
		{
			notificationsPrinter.printAlreadyInCollection(wildBosseMon.getName());
			onCaughtAlreadyInCollection(playerCollection, wildBosseMon);
		}
	}

	public void onCaughtAlreadyInCollection(PlayerCollection playerCollection, WildBosseMon wildBosseMon)
	{
		CollectedBosseMon collectedBosseMon = playerCollection.getBosseMon(wildBosseMon.getId());

		int experienceGained = experienceConverterService.convertToExperience(collectedBosseMon);
		int totalLevelsEarned = collectedBosseMon.addExperience(experienceGained);

		notificationsPrinter.printExperienceEarned(wildBosseMon.getName(), experienceGained);
		if (totalLevelsEarned != 0) notificationsPrinter.printLevelUp(wildBosseMon.getName(), totalLevelsEarned);
		int fragments = fragmentConverterService.convertToFragments(collectedBosseMon);
		playerCollection.addToFragments(fragments);
		notificationsPrinter.printFragmentsAdded(fragments);

		// TODO: add fragments logic here as well!

	}

	public boolean playerIsKiller(Player player, NPC npc)
	{
		boolean playerIsKiller = npc.getInteracting() == player;
		if (playerIsKiller) log.debug(player.getName() + " killed and is attempting to catch " + npc.getName());
		return playerIsKiller;
	}

}
