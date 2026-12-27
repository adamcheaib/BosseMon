package com.bossemon.model.mapper;

import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.persistence.CollectedBosseMonDocument;
import com.bossemon.persistence.PlayerCollectionDocument;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class PlayerCollectionMapper
{

	@Inject
	private BossemonMapper bossemonMapper;

	public PlayerCollectionDocument toJsonFormat(PlayerCollection playerCollection)
	{
		String username = playerCollection.getUsername();
		ArrayList<CollectedBosseMonDocument> dtoCollection = (ArrayList<CollectedBosseMonDocument>) playerCollection
				.getCollection().stream()
				.map(cbm -> bossemonMapper.toDto(cbm))
				.collect(Collectors.toList());

		return new PlayerCollectionDocument(username, dtoCollection);
	}

	public PlayerCollection toPlayerCollection(PlayerCollectionDocument playerCollectionDocument)
	{
		String username = playerCollectionDocument.getUsername();

		ArrayList<CollectedBosseMon> bossemonCollection = (ArrayList<CollectedBosseMon>) playerCollectionDocument
				.getCollection()
				.stream()
				.map(dto -> bossemonMapper.toCollectedBosseMon(dto))
				.collect(Collectors.toList());

		return new PlayerCollection(username, bossemonCollection);
	}
}
