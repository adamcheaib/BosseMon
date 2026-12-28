package com.bossemon.logic;

import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;

@Slf4j
public class CatchCalculator
{
	private final SecureRandom random = new SecureRandom();
	private final double LEVEL_FACTOR = 0.04;
	private final double MIN_CHANCE = 5.0;
	private final double MAX_CHANCE = 95.0;



	public int roll()
	{
		return random.nextInt(100) + 1;
	}

	public double calculateChance(int combatLevel, int weaponModifier)
	{
		double baseChance = 100.0 / (1.0 + LEVEL_FACTOR * combatLevel);
		double finalChance = baseChance + weaponModifier;
		return Math.max(MIN_CHANCE, Math.min(MAX_CHANCE, finalChance));
	}
}
