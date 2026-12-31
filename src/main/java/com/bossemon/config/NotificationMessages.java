package com.bossemon.config;

import lombok.Getter;

import java.awt.Color;

public enum NotificationMessages
{
	ALREADY_IN_COLLECTION("BosseMon: You already have [] in your collection!", new Color(139, 0, 0)),
	YOU_CAUGHT("BosseMon: [] has been added to your collection!", Color.GREEN),
	YOU_FAILED("BosseMon: You failed to catch []", Color.GREEN),
	ROLL_SUCCESS("BosseMon: Your roll was successful!", new Color(0, 100, 0)),
	ROLL_FAILED("BosseMon: Your roll failed!", Color.RED),
	ROLL_OUTPUT("BosseMon: You rolled []", Color.BLACK);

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
}
