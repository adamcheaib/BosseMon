package com.bossemon.service;

import com.bossemon.logic.CatchCalculator;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;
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

	@Inject
	private EventBus eventBus;

	// For output
	@Getter
	int previousRoll;

	@Getter
	double previousChance;

	public BosseMonCatchService(EquipmentService equipmentService)
	{
		this.equipmentService = equipmentService;
		this.catchCalculator = new CatchCalculator();
		log.debug("BosseMon: BosseMonCatchService loaded!");
	}

	public boolean attemptCatch(WildBosseMon wildBosseMon, Item equippedMainHand)
	{
		int weaponModifier = equipmentService.calculateWeaponModifier(equippedMainHand, wildBosseMon);
		int roll = catchCalculator.roll();
		double chance = catchCalculator.calculateChance(wildBosseMon.getCombatLevel(), weaponModifier);

		previousRoll = roll;
		previousChance = chance;

		return chance >= roll;
	}

	public boolean playerIsKiller(Player player, NPC npc)
	{
		boolean playerIsKiller = npc.getInteracting() == player;
		if (playerIsKiller) log.debug(player.getName() + " killed and is attempting to catch " + npc.getName());
		return playerIsKiller;
	}

}
