package com.bossemon;

import com.bossemon.config.BosseMonConfig;
import com.bossemon.logic.InteractionManager;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;
import com.bossemon.overlay.BosseMonOverlay;
import com.bossemon.service.BossemonService;
import com.bossemon.service.PlayerCollectionService;
import com.google.inject.Provides;

import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import java.util.ArrayList;

@Slf4j
@PluginDescriptor(
		name = "BosseMon"
)
public class BosseMonPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private BosseMonConfig bosseMonConfig;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private BosseMonOverlay bosseMonOverlay;

	@Inject
	private BossemonService bossemonService;

	@Inject
	PlayerCollectionService playerCollectionService;

	private Player player;

	// TODO: use this for persisting data in the database/JSON file.
	private long accountHash;

	private InteractionManager interactionManager;

	@Override
	protected void startUp() throws Exception
	{
		// TODO: fetch collected monsters here. If it fails, run from a local file. <-- double check if needed.
		log.debug("BosseMon plugin initiated!");
		bossemonService.populate();
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Example stopped!");
	}


	public void loadData(Player player)
	{
		if (player != this.player || this.player == null)
		{
			String accountHashStr = String.valueOf(accountHash);
			this.player = player;
			playerCollectionService.populate(accountHashStr);

			if (playerCollectionService.checkIfPlayerDataExists(accountHashStr))
			{

				ArrayList<CollectedBosseMon> currentPlayerCollection = playerCollectionService
						.getPlayerCollectionOnHash(accountHashStr)
						.getCollection();

				for (CollectedBosseMon collectedBosseMon : currentPlayerCollection)
				{
					WildBosseMon wildBosseMon = bossemonService.getBosseMonOnId(collectedBosseMon.getId());
					playerCollectionService.loadAllDataForCollectedBosseMons(wildBosseMon, collectedBosseMon);
				}
			} else {
				String username = client.getLocalPlayer().getName();
				playerCollectionService.createNewUser(accountHashStr, username);
			}

			log.debug("Loaded data for all collected BosseMons!");
			log.debug("Game data loaded!");
		}
	}

	public boolean checkIfPlayerIsKiller(Player player, NPC npc)
	{
		if (player != null) log.debug(this.player.getName());
		boolean playerIsKiller = npc.getInteracting() == client.getLocalPlayer();
		return playerIsKiller;
	}

	public void checkIfNewBosseMon(NPC deadNpc)
	{
		String accountHashStr = String.valueOf(accountHash);
		PlayerCollection currentPlayerCollection = playerCollectionService.getPlayerCollectionOnHash(accountHashStr);

		String actorName = deadNpc.getName();
		WildBosseMon bossemon = bossemonService.getBosseMonOnName(actorName);

		if (bossemon == null)
		{
			log.debug("Entity is not a valid bossemon");
			return;
		}

		boolean playerAlreadyHas = playerCollectionService.checkIfPlayerHasBosseMon(currentPlayerCollection, bossemon);

		if (!playerAlreadyHas)
		{
			CollectedBosseMon newBosseMon = new CollectedBosseMon(bossemon, 1, 0, 100);
			playerCollectionService.addBossemonToPlayerCollection(currentPlayerCollection, newBosseMon);
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", bossemon.getName() + " was added to your collection!", "BosseMonPlugin");
			playerCollectionService.saveAllPlayersCollections();
		}
		else
		{
			log.debug("Player already has " + deadNpc.getName() + " in their collection!");
			// TODO: add fragmentation logic here.
		}
	}


	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			this.accountHash = client.getAccountHash();
			client.addChatMessage(ChatMessageType.CLAN_CHAT, "", "This plugin would not have been made possible without the love and support from Sup3r Z1ko", "The Gods of Runescape");
			this.interactionManager = new InteractionManager(client, itemManager);
		}
	}

	@Subscribe
	public void onGameTick(GameTick gameTick)
	{
		Player player = client.getLocalPlayer();
		loadData(player);
	}

	// TODO: Event for when rolling dice for the monster to be caught!
	@Subscribe
	public void onActorDeath(ActorDeath actorDeath)
	{
		Actor actor = actorDeath.getActor();
		NPC deadNpc = (NPC) actor;
		Player currentPlayer = client.getLocalPlayer();

		// TODO: Ensures that this only triggers if it is the player themselves that kill the mob.
		// TODO: Needs to be implemented so that it is the player themselves or a party member!
		if (checkIfPlayerIsKiller(currentPlayer, deadNpc))
		{
			checkIfNewBosseMon(deadNpc);

//			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "You are da killa!", null);
//			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", actorDeath.getActor().getName() + " died peacefully", null);
//			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", deadNpc.getId() + " died peacefully", null);

//			String killer = deadNpc.getInteracting().getName();
//			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", deadNpc.getId() + " died peacefully by " + killer, null);
		}

		interactionManager.catchBosseMon();
	}

	@Provides
	BosseMonConfig provideBossDexConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BosseMonConfig.class);
	}
}
