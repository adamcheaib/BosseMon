package com.bossemon.model;

import com.google.gson.annotations.Expose;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;

@Slf4j
@Getter
public class PlayerCollection
{
	@Expose
	private String username;

	@Expose
	private int fragments;

	@Expose
	private ArrayList<CollectedBosseMon> collection;

	public PlayerCollection()
	{

	}

	public PlayerCollection(String username, ArrayList<CollectedBosseMon> collection)
	{
		this.username = username;
		this.fragments = 0;
		this.collection = collection;
	}

	public PlayerCollection(String username, int fragments, ArrayList<CollectedBosseMon> collection)
	{
		this.username = username;
		this.fragments = fragments;
		this.collection = collection;
	}

	public void addBosseMonToCollection(CollectedBosseMon bossemonToAdd)
	{
		collection.add(bossemonToAdd);
	}

	public String getUsername()
	{
		return username;
	}

	public ArrayList<CollectedBosseMon> getCollection()
	{
		return collection;
	}

	public int getFragments()
	{
		return fragments;
	}

	public void addToFragments(int amount) throws IllegalArgumentException
	{
		if (amount <= 0) throw new IllegalArgumentException("Amount to add to fragments must be greater than 0!");
		this.fragments += amount;
	}

	public void removeFromFragments(int amount)
	{
		int afterRemoval = this.fragments - amount;

		if (afterRemoval < 0) this.fragments = 0;
		else this.fragments = afterRemoval;
	}

	public CollectedBosseMon checkIfBosseMonInCollection(WildBosseMon wildBosseMon)
	{
		for (CollectedBosseMon cbm : collection)
		{
			if (cbm.getId() == wildBosseMon.getId())
			{
				return cbm;
			}
		}

		return null;
	}

	public CollectedBosseMon getBosseMon(int id)
	{
		for (CollectedBosseMon cbm : collection)
		{
			if (cbm.getId() == id) return cbm;
		}

		log.debug("No CBM with ID " + id + " was found!");
		return null;
	}

	public CollectedBosseMon getBosseMon(String name)
	{
		for (CollectedBosseMon cbm : collection)
		{
			if (cbm.getName().equalsIgnoreCase(name)) return cbm;
		}

		return null;
	}
}
