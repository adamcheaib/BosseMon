package com.bossemon.persistence;

import com.bossemon.config.BosseMonAttackStyles;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.WildBosseMon;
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
	private HashMap<String, CollectedBosseMon> collectedBosseMons;

	private final String FILE_NAME = "/bossemons.json";
	private final BosseMonJsonHandler jsonHandler = new BosseMonJsonHandler(FILE_NAME);

	public void readAllBosseMonData()
	{
		Type t = new TypeToken<HashMap<String, WildBosseMon>>()
		{
		}.getType();

		try
		{
			allWildBosseMons = jsonHandler.readJson(t);

			if (allWildBosseMons == null)
			{
				log.debug("No BosseMons were loaded!");
			}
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
			log.debug("The current Wild BosseMon is: " + allWildBosseMons.get(key).getName());
			if (allWildBosseMons.get(key).getId() == id) return allWildBosseMons.get(key);
		}

		log.debug("No BosseMon with ID " + id + " was found!");
		return null;
	}
}
