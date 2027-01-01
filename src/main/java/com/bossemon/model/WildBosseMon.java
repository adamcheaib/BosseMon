package com.bossemon.model;

import com.bossemon.util.BosseMonWeaknesses;
import com.google.gson.annotations.Expose;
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
	private BosseMonWeaknesses weakness;

	@Expose
	private BosseMonWeaknesses attackStyle;

	@Setter
	private int combatLevel;

	public WildBosseMon()
	{
	}

	public WildBosseMon(int id, String name, BosseMonWeaknesses weakness, BosseMonWeaknesses attackStyle)
	{
		this.id = id;
		this.name = name;
		this.weakness = weakness;
		this.attackStyle = attackStyle;
	}
}
