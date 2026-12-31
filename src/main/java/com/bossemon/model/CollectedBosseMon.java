package com.bossemon.model;

import com.bossemon.config.BosseMonAttackStyles;
import com.google.gson.annotations.Expose;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
public class CollectedBosseMon implements BosseMon, Serializable
{

	@Expose
	private int id;

	@Setter
	private String name;

	@Setter
	private BosseMonAttackStyles weakness;

	@Setter
	private BosseMonAttackStyles attackStyle;

	@Expose
	private int level = 1;

	@Expose
	private int experience = 0;

	@Expose
	private int nextLevel = 100;

	public CollectedBosseMon(WildBosseMon wildBosseMon, int level, int experience, int nextLevel)
	{
		this.id = wildBosseMon.getId();
		this.name = wildBosseMon.getName();
		this.level = level;
		this.experience = experience;
		this.nextLevel = nextLevel;
		this.weakness = wildBosseMon.getWeakness();
		this.attackStyle = wildBosseMon.getAttackStyle();
	}

	public CollectedBosseMon(int id, String name, int level, int experience, int nextLevel, BosseMonAttackStyles weakness, BosseMonAttackStyles attackStyle)
	{
		this.id = id;
		this.name = name;
		this.level = level;
		this.experience = experience;
		this.nextLevel = nextLevel;
		this.weakness = weakness;
		this.attackStyle = attackStyle;
	}

	// TODO: make a formula for converting to fragments!
	public int convertToFragments()
	{
		return 1;
	}
}
