package com.bossemon.config;

import lombok.Getter;

import java.awt.Color;

public enum CustomColors
{
	RED(new Color(139,0,0)),
	GREEN(new Color(0, 100, 0));

	@Getter
	private Color color;

	CustomColors(Color color)
	{
		this.color = color;
	}
}
