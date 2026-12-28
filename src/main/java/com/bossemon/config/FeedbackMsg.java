package com.bossemon.config;

public class FeedbackMsg
{
	public static String msgAlreadyInCollection(String name)
	{
		return "§4You already have " + name + " in your collection!";
	}

	public static String msgYouCaught(String name)
	{
		return "§2" + name + " has been added to your collection!";
	}

	public static String msgYouFailed(String name)
	{
		return "§cYou failed to catch " + name + "!";
	}

}
