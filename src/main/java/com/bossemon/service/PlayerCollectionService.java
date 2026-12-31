package com.bossemon.service;

import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;
import com.bossemon.persistence.PlayerCollectionRepository;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;

@Slf4j
public class PlayerCollectionService
{
	@Inject
	private PlayerCollectionRepository playerCollectionRepository;

	public void populate(String accountHash)
	{
		playerCollectionRepository.readAllPlayerData(accountHash);
	}

	public PlayerCollection getPlayerCollectionOnHash(String accountHash)
	{
		return playerCollectionRepository.getPlayerCollectionOnHash(accountHash);
	}

	/**
	 * Returns false if the bossemon is already in collection. */
	public void addBossemonToPlayerCollection(PlayerCollection playerCollection, CollectedBosseMon bosseMon)
	{
			log.debug("New BosseMon was added!");
			playerCollection.addBosseMonToCollection(bosseMon);
	}

	public void addFragmentsToPlayerCollection(PlayerCollection playerCollection, int amount)
	{
		playerCollection.addToFragments(amount);
	}

	public boolean bosseMonAlreadyInCollection(PlayerCollection playerCollection, WildBosseMon wildBosseMon)
	{
		return playerCollection.checkIfBosseMonInCollection(wildBosseMon) != null;
	}

	public void loadAllDataForCollectedBosseMons(WildBosseMon wildBosseMon, CollectedBosseMon collectedBosseMon)
	{
		collectedBosseMon.setName(wildBosseMon.getName());
		collectedBosseMon.setAttackStyle(wildBosseMon.getAttackStyle());
		collectedBosseMon.setWeakness(wildBosseMon.getWeakness());
	}

	public void createNewUser(String accountHash, String username)
	{
		playerCollectionRepository.createNewUserData(accountHash, username);
	}

	public boolean checkIfPlayerDataExists(String accountHash)
	{
		return playerCollectionRepository.checkIfPlayerExists(accountHash);
	}

	public void saveAllPlayersCollections()
	{
		playerCollectionRepository.saveAllPlayersCollections();
	}


}
