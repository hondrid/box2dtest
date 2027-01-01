package com.mygdx.game.body;

/** What a pixel is made of. The color is only how it gets drawn. */
public enum Material
{
	// minPart is how many touching pixels a part needs to work (0 = not a part)
	EMPTY('.', 0x00000000, 0),
	HULL('H', 0x8c949eff, 0),
	REACTOR('R', 0xffb020ff, 24),
	ENGINE('E', 0x3c8cffff, 20),
	WEAPON('W', 0xe0413cff, 12),
	LIFE_SUPPORT('L', 0x46c86eff, 16);

	// values() copies the array on every call, so keep one
	private static final Material[] ALL = values();

	/** The letter used in ship files. Never change one that is in use. */
	public final char code;
	public final int rgba;
	public final int minPart;

	Material(char code, int rgba, int minPart)
	{
		this.code = code;
		this.rgba = rgba;
		this.minPart = minPart;
	}

	/** Unknown letters load as empty. */
	public static Material fromCode(char code)
	{
		for(Material m : ALL)
		{
			if(m.code == code) return m;
		}
		return EMPTY;
	}

	public static Material of(byte id)
	{
		return ALL[id];
	}
}
