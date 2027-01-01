package com.bossemon.config;

import lombok.Getter;

import java.awt.Color;

public enum NotificationMessages
{
	ALREADY_IN_COLLECTION("BosseMon: You already have [] in your collection!", CustomColors.RED.getColor()),
	YOU_CAUGHT("BosseMon: [] has been added to your collection!", CustomColors.GREEN.getColor()),
	YOU_FAILED("BosseMon: You failed to catch []", CustomColors.RED.getColor()),
	ROLL_SUCCESS("BosseMon: Your roll was successful!", CustomColors.GREEN.getColor()),
	ROLL_FAILED("BosseMon: Your roll failed!", CustomColors.RED.getColor()),
	ROLL_OUTPUT("BosseMon: You rolled []", Color.BLACK),
	EXPERIENCE_EARNED("BosseMon: [] gained () XP!", CustomColors.GREEN.getColor()),
	LEVEL_EARNED("BosseMon: [] earned () level(s)!", CustomColors.GREEN.getColor()),
	FRAGMENTS_EARNED("BosseMon: you gained [] fragments!", CustomColors.GREEN.getColor());

	@Getter
	private String msg;

	@Getter
	private Color color;

	NotificationMessages(String msg, Color color)
	{
		this.msg = msg;
		this.color = color;
	}

	public String getFormattedMsg(String addition)
	{
		return this.msg.replace("[]", addition);
	}

	public String getFormattedMsg(String addition1, String addition2)
	{
		return this.msg.replace("[]", addition1).replace("()", addition2);
	}
}
