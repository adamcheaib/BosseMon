package com.bossemon.util;

import com.bossemon.config.NotificationMessages;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;

import java.awt.*;

// TODO: make a config item that either triggers after some delay. This can be disabled via settings.
@Slf4j
public class NotificationsPrinterUtil
{
	private ChatMessageManager chatMessageManager;

	public NotificationsPrinterUtil(ChatMessageManager chatMessageManager)
	{
		log.debug("BosseMon: NotificationsPrinter loaded!");
		this.chatMessageManager = chatMessageManager;
	}

	private QueuedMessage generateColoredQueuedMsg(String msg, Color color)
	{
		String formattedMsg = new ChatMessageBuilder().append(color, msg).build();
		return QueuedMessage.builder().type(ChatMessageType.GAMEMESSAGE).runeLiteFormattedMessage(formattedMsg).build();
	}

	public void printSuccessRoll()
	{
		QueuedMessage notificationSuccessRoll = generateColoredQueuedMsg
				(
						NotificationMessages.ROLL_SUCCESS.getMsg(),
						NotificationMessages.ROLL_SUCCESS.getColor()
				);

		chatMessageManager.queue(notificationSuccessRoll);
	}

	public void printFailedRoll()
	{
		QueuedMessage notificationFailedRoll = generateColoredQueuedMsg
				(
						NotificationMessages.ROLL_FAILED.getMsg(),
						NotificationMessages.ROLL_FAILED.getColor()
				);

		chatMessageManager.queue(notificationFailedRoll);
	}

	public void printCaught(String msg)
	{
		QueuedMessage notificationCaught = generateColoredQueuedMsg
				(
						NotificationMessages.YOU_CAUGHT.getFormattedMsg(msg),
						NotificationMessages.YOU_CAUGHT.getColor()
				);

		chatMessageManager.queue(notificationCaught);
	}

	public void printAlreadyInCollection(String msg)
	{
		QueuedMessage notificationAlreadyInCollection = generateColoredQueuedMsg
				(
						NotificationMessages.ALREADY_IN_COLLECTION.getFormattedMsg(msg),
						NotificationMessages.ALREADY_IN_COLLECTION.getColor()
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}

	public void printRoll(int roll, double chance)
	{
		String rollStr = roll + "/" + (int) chance;

		Color color = chance >= roll ? NotificationMessages.ROLL_SUCCESS.getColor() : NotificationMessages.ROLL_FAILED.getColor();

		QueuedMessage notificationAlreadyInCollection = generateColoredQueuedMsg
				(
						NotificationMessages.ROLL_OUTPUT.getFormattedMsg(rollStr),
						color
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}

	public void printExperienceEarned(String name, int experienceGained)
	{
		QueuedMessage notificationAlreadyInCollection = generateColoredQueuedMsg
				(
						NotificationMessages.EXPERIENCE_EARNED.getFormattedMsg(name, String.valueOf(experienceGained)),
						NotificationMessages.EXPERIENCE_EARNED.getColor()
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}

	public void printLevelUp(String name, int levelsEarned)
	{
		QueuedMessage notificationAlreadyInCollection = generateColoredQueuedMsg
				(
						NotificationMessages.LEVEL_EARNED.getFormattedMsg(name, String.valueOf(levelsEarned)),
						NotificationMessages.LEVEL_EARNED.getColor()
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}

	public void printFragmentsAdded(int amount)
	{
		QueuedMessage notificationFragmentsEarned = generateColoredQueuedMsg
				(
						NotificationMessages.FRAGMENTS_EARNED.getFormattedMsg(String.valueOf(amount)),
						NotificationMessages.FRAGMENTS_EARNED.getColor()
				);

		chatMessageManager.queue(notificationFragmentsEarned);
	}
}
