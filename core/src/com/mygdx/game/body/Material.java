package com.mygdx.game.body;

/** What a pixel is made of. The color is only how it gets drawn. */
public enum Material
{
	// minPart is how many touching pixels a part needs to work (0 = not a part)
	EMPTY(0x00000000, 0),
	HULL(0x8c949eff, 0),
	REACTOR(0xffb020ff, 24),
	ENGINE(0x3c8cffff, 20),
	WEAPON(0xe0413cff, 12),
	LIFE_SUPPORT(0x46c86eff, 16);

	// values() copies the array on every call, so keep one
	private static final Material[] ALL = values();

	public final int rgba;
	public final int minPart;

	Material(int rgba, int minPart)
	{
		this.rgba = rgba;
		this.minPart = minPart;
	}

	public static Material of(byte id)
	{
		return ALL[id];
	}
}
