package com.bossemon.persistence;

import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.google.gson.reflect.TypeToken;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;

@Slf4j
public class PlayerCollectionRepository
{
	@Setter
	private HashMap<String, PlayerCollection> allPlayersCollections = new HashMap<>();

	private final String FILE_NAME = "/playerCollection.json";
	private final BosseMonJsonHandler jsonHandler = new BosseMonJsonHandler(FILE_NAME);

	public void readAllPlayerData(String accountHash)
	{
		try
		{
			log.debug("Loading all player collections!");

			Type type = new TypeToken<HashMap<String, PlayerCollection>>()
			{
			}.getType();

			allPlayersCollections = jsonHandler.readJson(type);
		} catch (Exception e)
		{
			throw new RuntimeException(e.getMessage());
		}
	}

	public void createNewUserData(String accountHash, String username)
	{
		ArrayList<CollectedBosseMon> emptyCollection = new ArrayList<>();
		PlayerCollection newPlayerCollection = new PlayerCollection(username, emptyCollection);
		allPlayersCollections.put(accountHash, newPlayerCollection);

		log.debug("New data created for " + username);
		saveAllPlayersCollections();
	}

	public boolean checkIfPlayerExists(String accountHash)
	{
		return allPlayersCollections.containsKey(accountHash);
	}

	// TODO: Persists the user information whilst using the accountHash as key!
	public void saveAllPlayersCollections()
	{
		jsonHandler.writeData(allPlayersCollections);
	}

	public PlayerCollection getPlayerCollectionOnHash(String accountHash)
	{
		return allPlayersCollections.get(accountHash);
	}
}
