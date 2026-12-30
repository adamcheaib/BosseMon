package com.bossemon.util;

import net.runelite.api.ChatMessageType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.QueuedMessage;

import java.awt.Color;

public class ColoredNotifications
{
	public static QueuedMessage printColoredMessage(String msg, Color color)
	{
		String formattedMsg = new ChatMessageBuilder().append(color, msg).build();
		return QueuedMessage.builder().type(ChatMessageType.GAMEMESSAGE).runeLiteFormattedMessage(formattedMsg).build();
	}
}
