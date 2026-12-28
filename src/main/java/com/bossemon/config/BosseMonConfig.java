package com.bossemon.config;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("BosseMon")
public interface BosseMonConfig extends Config
{
	@ConfigItem(
			keyName = "greeting",
			name = "Welcome Greeting",
			description = "The message to show to the user when they login"
	)
	default String greeting()
	{
		return "Motherfucker!";
	}

	@ConfigItem(
			keyName = "akosdskad",
			name = "QWUQEUQWE",
			description = "aoskdaoskd"
	)
	default String hoho()
	{
		return "HOHO NIQ";
	}

	@ConfigItem(keyName = "qwe", name = "nada", description = "nada")
	default String msgAlreadyInCollection(String name)
	{
		return "§4You already have " + name + " in your collection!";
	}

	default String msgYouCaught(String name)
	{
		return "§2" + name + " has been added to your collection!";
	}

	default String msgYouFailed(String name)
	{
		return "§cYou failed to catch " + name + "!";
	}
}
