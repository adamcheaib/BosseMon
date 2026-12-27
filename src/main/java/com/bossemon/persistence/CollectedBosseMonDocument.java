package com.bossemon.persistence;

public class CollectedBosseMonDocument
{
	private int id;
	private int level;
	private int experience;
	private int nextLevel;

	public CollectedBosseMonDocument(int id, int level, int experience, int nextLevel)
	{
		this.id = id;
		this.level = level;
		this.experience = experience;
		this.nextLevel = nextLevel;
	}


	public int getId()
	{
		return id;
	}

	public void setId(int id)
	{
		this.id = id;
	}

	public int getLevel()
	{
		return level;
	}

	public void setLevel(int level)
	{
		this.level = level;
	}

	public int getExperience()
	{
		return experience;
	}

	public void setExperience(int experience)
	{
		this.experience = experience;
	}

	public int getNextLevel()
	{
		return nextLevel;
	}

	public void setNextLevel(int nextLevel)
	{
		this.nextLevel = nextLevel;
	}
}
