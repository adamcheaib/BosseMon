package com.bossemon.persistence;

import com.bossemon.config.BosseMonAttackStyles;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.WildBosseMon;
import com.bossemon.util.BossemonJsonHandler;
import com.google.gson.reflect.TypeToken;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Type;
import java.util.HashMap;

@Slf4j
public class BosseMonRepository
{
	@Getter
	private HashMap<String, WildBosseMon> allWildBosseMons;

	private final String FILE_NAME = "/bossemons.json";
	private final BossemonJsonHandler bossemonJsonHandler = new BossemonJsonHandler(FILE_NAME);

	// TODO: make it fetch from the database/API first. All persistence here will be made remote.
	public void readAllBosseMonData()
	{
		Type t = new TypeToken<HashMap<String, WildBosseMon>>()
		{
		}.getType();

		try
		{
			allWildBosseMons = bossemonJsonHandler.readJson(t);

			if (allWildBosseMons == null)
			{
				log.debug("No BosseMons were loaded!");
				return;
			}

			log.debug("All BosseMons loaded successfully!");
		} catch (Exception e)
		{
			throw new RuntimeException(e);
		}
	}

	public WildBosseMon getBosseMonOnName(String name)
	{
		return allWildBosseMons.get(name);
	}

	public BosseMonAttackStyles getBosseMonWeakness(String name)
	{
		return allWildBosseMons.get(name).getWeakness();
	}

	public BosseMonAttackStyles getBosseMonAttackStyle(String name)
	{
		return allWildBosseMons.get(name).getAttackStyle();
	}

	public WildBosseMon getBosseMonOnId(int id)
	{
		for (String key : allWildBosseMons.keySet())
		{
			if (allWildBosseMons.get(key).getId() == id) return allWildBosseMons.get(key);
		}

		log.debug("No BosseMon with ID " + id + " was found!");
		return null;
	}
}
