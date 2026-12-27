package com.bossemon.model;

import com.bossemon.config.BosseMonAttackStyles;
import com.google.gson.annotations.Expose;
import lombok.Getter;

@Getter
public class CollectedBosseMon extends BosseMon
{

	@Expose
	private int id;

	private String name;

	private BosseMonAttackStyles weakness;

	private BosseMonAttackStyles attackStyle;

	@Expose
	private int level = 1;

	@Expose
	private int experience = 0;

	@Expose
	private int nextLevel = 100;

	public CollectedBosseMon(BosseMon bosseMon, int level, int experience, int nextLevel)
	{
		this.id = bosseMon.getId();
		this.level = level;
		this.experience = experience;
		this.nextLevel = nextLevel;
		this.weakness = bosseMon.getWeakness();
		this.attackStyle = bosseMon.getAttackStyle();
	}

	// TODO: make a formula for converting to fragments!
	public int convertToFragments()
	{
		return 1;
	}
}
