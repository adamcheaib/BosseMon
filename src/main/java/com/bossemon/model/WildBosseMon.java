package com.bossemon.model;

import com.bossemon.config.BosseMonAttackStyles;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
public class WildBosseMon implements BosseMon, Serializable
{
	@Expose
	private int id;

	@Expose
	private String name;

	@Expose
	private BosseMonAttackStyles weakness;

	@Expose
	private BosseMonAttackStyles attackStyle;

	@Setter
	private int combatLevel;

	public WildBosseMon()
	{
	}

	public WildBosseMon(int id, String name, BosseMonAttackStyles weakness, BosseMonAttackStyles attackStyle)
	{
		this.id = id;
		this.name = name;
		this.weakness = weakness;
		this.attackStyle = attackStyle;
	}
}
