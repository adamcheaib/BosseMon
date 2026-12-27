package com.bossemon.persistence;

import java.util.ArrayList;


public class PlayerCollectionDocument
{
	private String username;
	private ArrayList<CollectedBosseMonDocument> collection;

	public PlayerCollectionDocument(String username, ArrayList<CollectedBosseMonDocument> collection)
	{
		this.username = username;
		this.collection = collection;
	}

	public PlayerCollectionDocument()
	{

	}

	public String getUsername()
	{
		return username;
	}

	public void setUsername(String username)
	{
		this.username = username;
	}

	public ArrayList<CollectedBosseMonDocument> getCollection()
	{
		return collection;
	}

	public void setCollection(ArrayList<CollectedBosseMonDocument> collection)
	{
		this.collection = collection;
	}
}
