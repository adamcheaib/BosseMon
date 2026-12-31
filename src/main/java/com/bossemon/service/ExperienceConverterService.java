package com.bossemon.service;

import com.bossemon.model.CollectedBosseMon;

public class ExperienceConverterService
{
	public int convertToExperience(CollectedBosseMon collectedBosseMon)
	{
		return (int) (collectedBosseMon.getNextLevel() * 0.25);
	}
}
