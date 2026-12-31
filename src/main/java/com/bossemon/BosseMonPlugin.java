package com.bossemon;

import com.bossemon.config.BosseMonConfig;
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
import com.bossemon.util.NotificationsPrinterUtil;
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

	private FragmentConverterService fragmentConverterService;

	private ExperienceConverterService experienceConverterService;

	private NotificationsPrinterUtil notificationsPrinterUtil;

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

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			log.debug("===== BosseMon Starting! ======");
			this.accountHash = client.getAccountHash();
			this.equipmentService = new EquipmentService(itemManager);
			this.experienceConverterService = new ExperienceConverterService();
			this.notificationsPrinterUtil = new NotificationsPrinterUtil(chatMessageManager);
			this.bosseMonCatchService = new BosseMonCatchService(equipmentService, notificationsPrinterUtil);
			this.fragmentConverterService = new FragmentConverterService();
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

		if (bosseMonCatchService.playerIsKiller(currentPlayer, deadNpc)) catchNewBosseMon(deadNpc);
	}

	@Provides
	BosseMonConfig provideBossDexConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BosseMonConfig.class);
	}

	public void loadData(Player player)
	{
		// Loads data for the first account signing in or when switching account.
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

	public void catchNewBosseMon(NPC deadNpc)
	{
		String accountHashStr = String.valueOf(accountHash);
		PlayerCollection currentPlayerCollection = playerCollectionService.getPlayerCollectionOnHash(accountHashStr);

		String creatureName = deadNpc.getName();
		WildBosseMon wildBosseMon = bossemonService.getBosseMonOnName(creatureName);

		if (wildBosseMon == null)
		{
			log.debug("Entity is not a valid BosseMon");
			return;
		}

		wildBosseMon.setCombatLevel(deadNpc.getCombatLevel());

		ItemContainer equippedGear = client.getItemContainer(InventoryID.EQUIPMENT);
		Item equippedMainHand = equippedGear.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());

		boolean caughtSuccess = bosseMonCatchService.catchBosseMon(currentPlayerCollection, wildBosseMon, equippedMainHand);
		if (caughtSuccess) playerCollectionService.persistAllPlayerCollectionData();
	}
}
