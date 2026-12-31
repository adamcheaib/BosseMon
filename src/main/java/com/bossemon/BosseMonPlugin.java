package com.bossemon;

import com.bossemon.config.BosseMonConfig;
import com.bossemon.logic.CatchCalculator;
import com.bossemon.service.ExperienceConverterService;
import com.bossemon.service.FragmentConverterService;
import com.bossemon.model.CollectedBosseMon;
import com.bossemon.model.PlayerCollection;
import com.bossemon.model.WildBosseMon;
import com.bossemon.overlay.BosseMonOverlay;
import com.bossemon.service.BosseMonCatchService;
import com.bossemon.service.BossemonService;
import com.bossemon.service.EquipmentService;
import com.bossemon.service.PlayerCollectionService;
import com.bossemon.util.NotificationsPrinter;
import com.google.inject.Provides;

import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.*;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.chat.ChatMessageManager;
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

	private EquipmentService equipmentService;

	private BosseMonCatchService bosseMonCatchService;

	// TODO: potentially remove from here
	private CatchCalculator catchCalculator;

	private FragmentConverterService fragmentConverterService;

	private ExperienceConverterService experienceConverterService;

	private NotificationsPrinter notificationsPrinter;

	private Player player;

	// TODO: use this for persisting data in the database/JSON file.
	private long accountHash;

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

	public void addBosseMonToPlayerCollection(PlayerCollection playerCollection, CollectedBosseMon newCollectedBosseMon)
	{
		playerCollectionService.addBossemonToPlayerCollection(playerCollection, newCollectedBosseMon);
		notificationsPrinter.printCaught(newCollectedBosseMon.getName());
		playerCollectionService.saveAllPlayersCollections();
	}

	public void catchNewBosseMon(NPC deadNpc)
	{
		String accountHashStr = String.valueOf(accountHash);
		PlayerCollection currentPlayerCollection = playerCollectionService.getPlayerCollectionOnHash(accountHashStr);

		String actorName = deadNpc.getName();
		WildBosseMon wildBosseMon = bossemonService.getBosseMonOnName(actorName);
		wildBosseMon.setCombatLevel(deadNpc.getCombatLevel());

		if (wildBosseMon == null)
		{
			log.debug("Entity is not a valid bossemon");
			return;
		}

		ItemContainer equippedGear = client.getItemContainer(InventoryID.EQUIPMENT);
		Item equippedMainHand = equippedGear.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());

		boolean bosseMonCaught = bosseMonCatchService.attemptCatch(wildBosseMon, equippedMainHand);
		notificationsPrinter.printRoll(bosseMonCatchService.getPreviousRoll(), bosseMonCatchService.getPreviousChance());

		// TODO: move this to BosseMonCatchService
		// TODO: make to fire the event of onBosseMonCaught
		if (bosseMonCaught)
		{
			notificationsPrinter.printSuccessRoll();
			boolean bosseMonInCollection = playerCollectionService.bosseMonAlreadyInCollection(currentPlayerCollection, wildBosseMon);

			if (!bosseMonInCollection)
			{
				CollectedBosseMon newCollectedBosseMon = new CollectedBosseMon(wildBosseMon, 1, 0, 100);
				addBosseMonToPlayerCollection(currentPlayerCollection, newCollectedBosseMon);
			}
			else
			{
				notificationsPrinter.printAlreadyInCollection(wildBosseMon.getName());
				// TODO: add fragmentation logic here.
			}
		}
		else
		{
			notificationsPrinter.printFailedRoll();
		}
	}


	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			log.debug("===== BosseMon Starting! ======");
			this.accountHash = client.getAccountHash();
			this.equipmentService = new EquipmentService(itemManager);
			this.bosseMonCatchService = new BosseMonCatchService(equipmentService);
			this.notificationsPrinter = new NotificationsPrinter(chatMessageManager);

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
		if (bosseMonCatchService.playerIsKiller(currentPlayer, deadNpc)) catchNewBosseMon(deadNpc);
	}

	@Provides
	BosseMonConfig provideBossDexConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BosseMonConfig.class);
	}
}
