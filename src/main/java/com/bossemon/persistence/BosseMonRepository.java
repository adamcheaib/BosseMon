package com.bossemon.persistence;

import com.bossemon.config.BosseMonAttackStyles;
import com.bossemon.model.BosseMon;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.net.URL;
import java.util.HashMap;

@Slf4j
public class BosseMonRepository
{
	private final Gson gson = new Gson();
	private HashMap<String, BosseMon> bossemons;

	public void populate()
	{
		if (bossemons != null) return;

		URL fileUrl = getClass().getResource("/bossemons.json");

		try (Reader reader = new FileReader(fileUrl.getPath()))
		{
			bossemons = gson.fromJson(reader, new TypeToken<HashMap<String, BosseMon>>()
			{
			}.getType());

		} catch (FileNotFoundException e)
		{
			throw new RuntimeException(e);
		} catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public BosseMon getBosseMonOnName(String name)
	{
		return bossemons.get(name);
	}

	public BosseMonAttackStyles getBosseMonWeakness(String name)
	{
		return bossemons.get(name).getWeakness();
	}

	public BosseMonAttackStyles getBosseMonAttackStyle(String name)
	{
		return bossemons.get(name).getAttackStyle();
	}

	public BosseMon getBosseMonOnId(int id)
	{
		for (String key : bossemons.keySet())
		{
			if (bossemons.get(key).getId() == id) return bossemons.get(key);
		}

		log.debug("No BosseMon with ID " + id + " was found!");
		return null;
	}
}
