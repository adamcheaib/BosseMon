package com.bossemon.persistence;

import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.mapper.BossemonMapper;
import com.bossemon.model.mapper.PlayerCollectionMapper;
import com.bossemon.service.BossemonService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;

@Slf4j
public class PlayerCollectionRepository
{
	private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
	private HashMap<String, PlayerCollectionDocument> allPlayersCollectionsDocument;
	private HashMap<String, PlayerCollection> allPlayersCollections;
	private PlayerCollection currentPlayerCollection;
	private final String FILE_NAME = "/playerCollection.json";

	@Inject
	private BossemonMapper bossemonMapper;

	@Inject
	private BossemonService bossemonService;

	@Inject
	private PlayerCollectionMapper playerCollectionMapper;

	URL url = getClass().getResource(FILE_NAME);

	public void populate(String accountHash, String username)
	{
		try (Reader reader = new FileReader(url.getPath()))
		{
			allPlayersCollectionsDocument = gson.fromJson(reader, new TypeToken<HashMap<String, PlayerCollectionDocument>>()
			{
			}.getType());

			for (String key : allPlayersCollectionsDocument.keySet())
			{
				PlayerCollection convertedPlayerCollection = playerCollectionMapper.toPlayerCollection(allPlayersCollectionsDocument.get(key));
				allPlayersCollections.put(key, convertedPlayerCollection);
			}

			loadPlayerData(accountHash, username);

		} catch (FileNotFoundException e)
		{
			throw new RuntimeException(e);
		} catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	private void loadPlayerData(String accountHash, String username)
	{

		if (checkIfPlayerExists(accountHash))
		{
			log.debug("Player exists. Loading user info!");
			loadCollectedBosseMons(accountHash, username);

		}
		else
		{
			log.debug("Player does not exist. Creating entry for user.");
			createNewUserData(accountHash, username);
		}
	}

	private void loadCollectedBosseMons(String accountHash, String username)
	{
		ArrayList<CollectedBosseMon> collection = (ArrayList<CollectedBosseMon>) allPlayersCollectionsDocument
				.get(accountHash).getCollection().stream()
				.map(bossemonMapper::toCollectedBosseMon)
				.collect(Collectors.toList());

		currentPlayerCollection = new PlayerCollection(username, collection);
	}

	private void createNewUserData(String accountHash, String username)
	{
		ArrayList<CollectedBosseMon> emptyCollection = new ArrayList<>();
		currentPlayerCollection = new PlayerCollection(username, emptyCollection);
		saveUser(accountHash, currentPlayerCollection);
	}

	private boolean checkIfPlayerExists(String accountHash)
	{
		return allPlayersCollectionsDocument.containsKey(accountHash);
	}

	// TODO: Persists the user information whilst using the accountHash as key!
	public void saveUser(String accountHash, PlayerCollection playerCollection)
	{
		PlayerCollectionDocument playerCollectionDocument = playerCollectionMapper.toJsonFormat(playerCollection);

		allPlayersCollectionsDocument.put(accountHash, playerCollectionDocument);

		try (FileWriter writer = new FileWriter(url.getPath()))
		{
			log.debug("Saving user to database!");
			gson.toJson(allPlayersCollectionsDocument, writer);

		} catch (IOException e)
		{
			log.debug("IO Exception during saving process!");
			throw new RuntimeException(e);
		} catch (JsonIOException e)
		{
			log.debug("JSON IO Exception during saving process!");
			throw new JsonIOException(e);
		}
	}

	public PlayerCollection getPlayerCollectionOnHash(String accountHash)
	{
		return allPlayersCollections.get(accountHash);
	}
}
