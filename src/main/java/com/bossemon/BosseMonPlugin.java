package com.bossemon;

import com.bossemon.config.BosseMonConfig;
import com.bossemon.config.NotificationMessages;
import com.bossemon.logic.CatchCalculator;
import com.bossemon.logic.CatchingManager;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;
import com.bossemon.overlay.BosseMonOverlay;
import com.bossemon.service.BossemonService;
import com.bossemon.service.PlayerCollectionService;
import com.bossemon.util.ColoredNotifications;
import com.google.inject.Provides;

import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import java.awt.*;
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
	private ChatMessageManager chatMessageManager;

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
	private PlayerCollectionService playerCollectionService;

	@Inject
	private CatchCalculator catchCalculator;

	private Player player;

	// TODO: use this for persisting data in the database/JSON file.
	private long accountHash;

	private CatchingManager catchingManager;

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
		log.debug("BosseMon stopped!");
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
			}
			else
			{
				String username = client.getLocalPlayer().getName();
				playerCollectionService.createNewUser(accountHashStr, username);
			}

			log.debug("Loaded data for all collected BosseMons!");
			log.debug("Game data loaded!");
		}
	}

	public boolean checkIfPlayerIsKiller(Player player, NPC npc)
	{
		boolean playerIsKiller = npc.getInteracting() == player;
		if (playerIsKiller) log.debug(this.player.getName() + " killed and is attempting to catch " + npc.getName());
		return playerIsKiller;
	}

	public void checkIfNewBosseMon(NPC deadNpc)
	{
		String accountHashStr = String.valueOf(accountHash);
		PlayerCollection currentPlayerCollection = playerCollectionService.getPlayerCollectionOnHash(accountHashStr);

		String actorName = deadNpc.getName();
		WildBosseMon bossemon = bossemonService.getBosseMonOnName(actorName);
		bossemon.setCombatLevel(deadNpc.getCombatLevel());

		if (bossemon == null)
		{
			log.debug("Entity is not a valid bossemon");
			return;
		}

		if (catchingManager.tryCatchBosseMon(bossemon))
		{
			QueuedMessage notificationSuccessRoll = ColoredNotifications.printColoredMessage
					(
							NotificationMessages.ROLL_SUCCESS.getMsg(),
							NotificationMessages.ROLL_SUCCESS.getColor()
					);

			chatMessageManager.queue(notificationSuccessRoll);

			boolean playerAlreadyHasBosseMon = playerCollectionService.checkIfPlayerHasBosseMon(currentPlayerCollection, bossemon);

			if (!playerAlreadyHasBosseMon)
			{
				CollectedBosseMon newBosseMon = new CollectedBosseMon(bossemon, 1, 0, 100);
				playerCollectionService.addBossemonToPlayerCollection(currentPlayerCollection, newBosseMon);

				QueuedMessage notificationCaught = ColoredNotifications.printColoredMessage
						(
								NotificationMessages.YOU_CAUGHT.getFormattedMsg(bossemon.getName()),
								NotificationMessages.YOU_CAUGHT.getColor()
						);

				chatMessageManager.queue(notificationCaught);
				playerCollectionService.saveAllPlayersCollections();
			}
			else
			{
				QueuedMessage notificationAlreadyInCollection = ColoredNotifications.printColoredMessage
						(
								NotificationMessages.ALREADY_IN_COLLECTION.getFormattedMsg(bossemon.getName()),
								NotificationMessages.ALREADY_IN_COLLECTION.getColor()
						);

				chatMessageManager.queue(notificationAlreadyInCollection);
				// TODO: add fragmentation logic here.
			}
		}
		else
		{
			QueuedMessage failedRoll = ColoredNotifications.printColoredMessage(
					NotificationMessages.ROLL_FAILED.getMsg(),
					NotificationMessages.ROLL_FAILED.getColor()
			);
			chatMessageManager.queue(failedRoll);
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			this.accountHash = client.getAccountHash();
			this.catchingManager = new CatchingManager(client, itemManager);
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
		if (checkIfPlayerIsKiller(currentPlayer, deadNpc)) checkIfNewBosseMon(deadNpc);
	}

	@Provides
	BosseMonConfig provideBossDexConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BosseMonConfig.class);
	}
}
