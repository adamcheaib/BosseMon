package com.bossemon.service;

import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;

public class ExperienceConverterService
{
	public int convertToExperience(PlayerCollection playerCollection, WildBosseMon wildBosseMon)
	{
		CollectedBosseMon collectedBosseMon = playerCollection.getBosseMon(wildBosseMon.getId());
		return (int) (collectedBosseMon.getNextLevel() * 0.25);
	}
}
