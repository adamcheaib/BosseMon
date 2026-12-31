package com.bossemon.service;

import com.bossemon.model.WildBosseMon;

public class FragmentConverterService
{
	public int convertToFragments(WildBosseMon wildBosseMon)
	{
		return wildBosseMon.getCombatLevel();
	}
}
