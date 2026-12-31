package com.bossemon.service;

import com.bossemon.config.BosseMonAttackStyles;
import com.bossemon.config.CatchChanceModifiers;
import com.bossemon.model.WildBosseMon;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;

import java.util.HashMap;

@Slf4j
public class EquipmentService
{
	private ItemManager itemManager;

	public EquipmentService(ItemManager itemManager)
	{
		this.itemManager = itemManager;
		log.debug("BosseMon: Equipment Service loaded!");
	}

	public int calculateWeaponModifier(Item equippedMainHand, WildBosseMon wildBosseMon)
	{
		int weaponModifier = 0;

		if (equippedMainHand == null)
		{
			weaponModifier = CatchChanceModifiers.BARE_HANDED_MODIFIER.getModifierAmount();
			log.debug("BosseMon: You are barehanded!");
			return weaponModifier;
		}

		BosseMonAttackStyles attackStyle = getMainWeaponAttackStyle(equippedMainHand);
		if (attackStyle != null && attackStyle == wildBosseMon.getWeakness()) weaponModifier = CatchChanceModifiers.WEAKNESS_MODIFIER.getModifierAmount();

		return weaponModifier;
	}

	private BosseMonAttackStyles getMainWeaponAttackStyle(Item equippedMainHand)
	{
		try
		{
			ItemStats itemStats = itemManager.getItemStats(equippedMainHand.getId());
			ItemEquipmentStats equipmentStats = itemStats.getEquipment();
			HashMap<BosseMonAttackStyles, Integer> weaponAttackStats = new HashMap<>();

			int crushPwr = equipmentStats.getAcrush();
			int magicPwr = equipmentStats.getAmagic();
			int rangePwr = equipmentStats.getArange();
			int slashPwr = equipmentStats.getAslash();
			int stabPwr = equipmentStats.getAstab();

			weaponAttackStats.put(BosseMonAttackStyles.CRUSH, crushPwr);
			weaponAttackStats.put(BosseMonAttackStyles.MAGIC, magicPwr);
			weaponAttackStats.put(BosseMonAttackStyles.RANGED, rangePwr);
			weaponAttackStats.put(BosseMonAttackStyles.SLASH, slashPwr);
			weaponAttackStats.put(BosseMonAttackStyles.STAB, stabPwr);

			BosseMonAttackStyles highestStat = BosseMonAttackStyles.CRUSH;

			for (BosseMonAttackStyles attackStyle : weaponAttackStats.keySet())
			{
				if (weaponAttackStats.get(attackStyle) > weaponAttackStats.get(highestStat)) highestStat = attackStyle;
			}

			return highestStat;
		} catch (Exception e)
		{
			return null;
		}
	}

	// For use in visualizations and outputs.
	public String getEquippedItemName(ItemComposition itemComposition)
	{
		return itemComposition.getName();
	}
}
