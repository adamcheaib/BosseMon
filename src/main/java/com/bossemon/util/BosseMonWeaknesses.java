package com.bossemon.util;

public enum BosseMonWeaknesses
{
	STAB("Melee"),
	SLASH("Melee"),
	CRUSH("Melee"),
	RANGED("Ranged"),
	MAGIC("Magic");

	private String category;

	BosseMonWeaknesses(String category)
	{
		this.category = category;
	}

	public String getCategory()
	{
		return this.category;
	}
}
