package com.bossemon.config;

import lombok.Getter;

public enum CatchChanceModifiers
{
	BARE_HANDED_MODIFIER(8),
	WEAKNESS_MODIFIER(5);

	@Getter
	private int modifierAmount;

	CatchChanceModifiers(int modifierAmount)
	{
		this.modifierAmount = modifierAmount;
	}
}