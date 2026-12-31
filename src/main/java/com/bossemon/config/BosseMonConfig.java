package com.bossemon.config;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("BosseMon")
public interface BosseMonConfig extends Config
{
	@ConfigItem(
			keyName="delay",
			name="Instant roll feedback",
			description = "Enable or disable the thrill of a roll by getting the feedback instantly after a kill"
	)
	default boolean enableRollDelay()
	{
		return true;
	}
}
