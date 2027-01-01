package com.mygdx.game.body;

/** What a pixel is made of. The color is only how it gets drawn. */
public enum Material
{
	// minPart is how many touching pixels a part needs to work (0 = not a part)
	EMPTY('.', 0x00000000, 0),
	HULL('H', 0x8c949eff, 0),
	REACTOR('R', 0xffb020ff, 9),
	ENGINE('E', 0x3c8cffff, 6),
	WEAPON('W', 0xe0413cff, 4),
	LIFE_SUPPORT('L', 0x46c86eff, 4),
	// raw material out of asteroids
	ICE('I', 0xa8d8f0ff, 0),
	CARBON('C', 0x4a423cff, 0),
	SILICATE('S', 0xa08a6aff, 0),
	IRON_NICKEL('N', 0xb8a89cff, 0),
	// station only
	DECK('D', 0x404046ff, 0),
	DOCK('K', 0xb09030ff, 0),
	REFINERY('F', 0xe08a2cff, 0),
	SHIPYARD('Y', 0x6797ccff, 0);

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
