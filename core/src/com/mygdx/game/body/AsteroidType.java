package com.mygdx.game.body;

/** The three big families of asteroid, with what each is made of here (a game simplification). */
public enum AsteroidType
{
	// share of all asteroids, then materials with how much of each
	C(0.75f, new Material[] { Material.CARBON, Material.ICE, Material.SILICATE }, new float[] { 0.45f, 0.30f, 0.25f }),
	S(0.17f, new Material[] { Material.SILICATE, Material.IRON_NICKEL }, new float[] { 0.75f, 0.25f }),
	M(0.08f, new Material[] { Material.IRON_NICKEL, Material.SILICATE }, new float[] { 0.85f, 0.15f });

	public final float share;
	final Material[] materials;
	final float[] amounts;

	AsteroidType(float share, Material[] materials, float[] amounts)
	{
		this.share = share;
		this.materials = materials;
		this.amounts = amounts;
	}

	/** Picks a type by how common it is, from a number between 0 and 1. */
	public static AsteroidType pick(float roll)
	{
		for(AsteroidType t : values())
		{
			roll -= t.share;
			if(roll < 0) return t;
		}
		return C;
	}
}
