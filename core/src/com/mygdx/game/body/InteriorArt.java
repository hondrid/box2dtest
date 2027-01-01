package com.mygdx.game.body;

/** How the inside of a station looks. Draws each tile as plain rectangles. */
public final class InteriorArt
{
	/** Size of one station pixel when you are inside. */
	public static final int TILE = 24;

	public interface Sink
	{
		/** x and y are the bottom left corner, in interior units. */
		void rect(float x, float y, float w, float h, int rgba);
	}

	public static void tile(Station s, int cx, int cy, Sink out)
	{
		Material m = s.grid.get(cx, cy);
		if(m == Material.EMPTY) return;
		float x = cx * TILE, y = cy * TILE;
		int grain = (int) (AsteroidForge.corner(cx, cy, 31) * 8);
		switch(m)
		{
			case DECK:
				out.rect(x, y, TILE, TILE, grey(0x26 + grain));
				out.rect(x + 1, y + 1, TILE - 2, TILE - 2, grey(0x30 + grain));
				out.rect(x + 3, y + 3, 2, 2, grey(0x4a));
				break;
			case DOCK:
				out.rect(x, y, TILE, TILE, 0x2a2a2eff);
				for(int i = 0; i < 3; i++)
				{
					out.rect(x + i * 8, y + 4, 4, TILE - 8, 0xb09030ff);
				}
				break;
			case HULL:
				out.rect(x, y, TILE, TILE, 0x1d1d1dff);
				out.rect(x + 2, y + 6, TILE - 4, TILE - 8, 0x686868ff);
				out.rect(x + 2, y + 2, TILE - 4, 4, 0x393939ff);
				break;
			default:
				int color = m == Material.REACTOR ? 0x62e5f7ff : m == Material.REFINERY ? 0xe08a2cff
						: m == Material.SHIPYARD ? 0x6797ccff : m == Material.LIFE_SUPPORT ? 0x4a9a60ff : m.rgba;
				out.rect(x, y, TILE, TILE, 0x1d1d1dff);
				out.rect(x + 2, y + 2, TILE - 4, TILE - 4, 0x525254ff);
				out.rect(x + 6, y + 6, TILE - 12, TILE - 12, color);
		}
	}

	/** A small person in a suit, centered on x, y. */
	public static void person(float x, float y, boolean facingLeft, Sink out)
	{
		out.rect(x - 5, y - 9, 4, 6, 0x8a8a8eff);   // legs
		out.rect(x + 1, y - 9, 4, 6, 0x8a8a8eff);
		out.rect(x - 7, y - 4, 14, 10, 0xc8c8ccff); // body
		out.rect(x - 5, y + 5, 10, 9, 0xe8e8ecff);  // helmet
		out.rect(facingLeft ? x - 5 : x - 1, y + 7, 6, 4, 0x2c3c8cff); // visor
	}

	private static int grey(int v)
	{
		return v << 24 | v << 16 | (v + 4) << 8 | 255;
	}
}
