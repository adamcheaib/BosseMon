package com.bossemon.model.mapper;

import com.bossemon.model.BosseMon;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.persistence.CollectedBosseMonDocument;
import com.bossemon.service.BossemonService;
import com.bossemon.service.PlayerCollectionService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;

@Slf4j
public class BossemonMapper
{

	@Inject
	private BossemonService bossemonService;

	@Inject
	private PlayerCollectionService playerCollectionService;

	public BosseMon toBosseMon(CollectedBosseMonDocument bosseMonData)
	{
		return bossemonService.getBosseMonOnId(bosseMonData.getId());
	}

	public CollectedBosseMon toCollectedBosseMon(BosseMon bosseMon, int level, int experience, int nextLevel)
	{
		BosseMon bosseMonInfo = bossemonService.getBosseMonOnId(bosseMon.getId());
		return new CollectedBosseMon(bosseMon, level, experience, nextLevel);
	}

	public CollectedBosseMon toCollectedBosseMon(CollectedBosseMonDocument collectedBosseMonDocument)
	{

		log.debug("LOGGING HERE!");
		log.debug("The Bossemon DTO ID is: " + collectedBosseMonDocument.getId());

		// TODO: find out why this is returning 0!
		// TODO: run the application and continue debugging!
		BosseMon bossemon = bossemonService.getBosseMonOnId(collectedBosseMonDocument.getId());
		log.debug("The name is " + bossemon.getName());

		return new CollectedBosseMon(
				bossemon,
				collectedBosseMonDocument.getLevel(),
				collectedBosseMonDocument.getExperience(),
				collectedBosseMonDocument.getNextLevel()
		);
	}

	public CollectedBosseMon toCollectedBosseMon(BosseMon bosseMon)
	{
		return new CollectedBosseMon(bosseMon, 1, 0, 100);

	}

	public CollectedBosseMonDocument toDto(CollectedBosseMon collectedBosseMon)
	{
		return new CollectedBosseMonDocument(
				collectedBosseMon.getId(),
				collectedBosseMon.getLevel(),
				collectedBosseMon.getExperience(),
				collectedBosseMon.getNextLevel()
		);
	}
}
