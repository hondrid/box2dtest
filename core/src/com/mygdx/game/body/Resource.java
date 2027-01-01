package com.mygdx.game.body;

/** Refined material, and the asteroid ore each comes from. */
public enum Resource
{
	METAL(Material.IRON_NICKEL),
	GLASS(Material.SILICATE),
	WATER(Material.ICE),
	COMPOSITE(Material.CARBON);

	public final Material ore;

	Resource(Material ore)
	{
		this.ore = ore;
	}
}
