package com.bossemon.util;

import com.bossemon.config.NotificationMessages;
import lombok.extern.slf4j.Slf4j;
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

	public void printSuccessRoll()
	{
		QueuedMessage notificationSuccessRoll = ColoredNotificationsUtil.getColoredMessage
				(
						NotificationMessages.ROLL_SUCCESS.getMsg(),
						NotificationMessages.ROLL_SUCCESS.getColor()
				);

		chatMessageManager.queue(notificationSuccessRoll);
	}

	public void printFailedRoll()
	{
		QueuedMessage notificationFailedRoll = ColoredNotificationsUtil.getColoredMessage
				(
						NotificationMessages.ROLL_FAILED.getMsg(),
						NotificationMessages.ROLL_FAILED.getColor()
				);

		chatMessageManager.queue(notificationFailedRoll);
	}

	public void printCaught(String msg)
	{
		QueuedMessage notificationCaught = ColoredNotificationsUtil.getColoredMessage
				(
						NotificationMessages.YOU_CAUGHT.getFormattedMsg(msg),
						NotificationMessages.YOU_CAUGHT.getColor()
				);

		chatMessageManager.queue(notificationCaught);
	}

	public void printAlreadyInCollection(String msg)
	{
		QueuedMessage notificationAlreadyInCollection = ColoredNotificationsUtil.getColoredMessage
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

		QueuedMessage notificationAlreadyInCollection = ColoredNotificationsUtil.getColoredMessage
				(
						NotificationMessages.ROLL_OUTPUT.getFormattedMsg(rollStr),
						color
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}

	public void printExperienceEarned(String name, int experienceGained)
	{
		QueuedMessage notificationAlreadyInCollection = ColoredNotificationsUtil.getColoredMessage
				(
						NotificationMessages.EXPERIENCE_EARNED.getFormattedMsg(name, String.valueOf(experienceGained)),
						NotificationMessages.EXPERIENCE_EARNED.getColor()
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}

	public void printLevelUp(String name, int levelsEarned)
	{
		QueuedMessage notificationAlreadyInCollection = ColoredNotificationsUtil.getColoredMessage
				(
						NotificationMessages.LEVEL_EARNED.getFormattedMsg(name, String.valueOf(levelsEarned)),
						NotificationMessages.LEVEL_EARNED.getColor()
				);

		chatMessageManager.queue(notificationAlreadyInCollection);
	}
}
