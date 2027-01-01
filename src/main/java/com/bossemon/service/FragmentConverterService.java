package com.bossemon.service;

import com.bossemon.model.BosseMon;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.WildBosseMon;

public class FragmentConverterService
{
	public int convertToFragments(CollectedBosseMon collectedBosseMon)
	{
		return collectedBosseMon.getLevel() * 10;
	}
}
