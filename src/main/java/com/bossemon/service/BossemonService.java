package com.bossemon.service;

import com.bossemon.model.WildBosseMon;
import com.bossemon.config.BosseMonAttackStyles;
import com.bossemon.persistence.BosseMonRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.HashMap;

@Slf4j
// TODO: move alot of storage and persistence operations to the BosseMonRepository class!
public class BossemonService
{
	@Inject
	private BosseMonRepository bosseMonRepository;

	public void populate()
	{
		bosseMonRepository.readAllBosseMonData();
	}

	public WildBosseMon getBosseMonOnName(String name)
	{
		return bosseMonRepository.getBosseMonOnName(name);
	}

	public BosseMonAttackStyles getBosseMonWeakness(String name)
	{
		return bosseMonRepository.getBosseMonOnName(name).getWeakness();
	}

	public BosseMonAttackStyles getBosseMonAttackStyle(String name)
	{
		return bosseMonRepository.getBosseMonOnName(name).getAttackStyle();
	}

	public WildBosseMon getBosseMonOnId(int id)
	{
		return bosseMonRepository.getBosseMonOnId(id);
	}

	public HashMap<String, WildBosseMon> getAllBosseMons()
	{
		return bosseMonRepository.getAllWildBosseMons();
	}
}
