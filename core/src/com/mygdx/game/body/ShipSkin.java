package com.mygdx.game.body;

/**
 * How a ship looks, in the style of shipSmall.png: gunmetal with dark edges and a glowing reactor.
 * A hand painted pixel wins over the automatic color. Nothing here changes how the ship works.
 */
public final class ShipSkin
{
	// gunmetal, from the outline inward
	private static final int[] HULL = { 0x1d1d1dff, 0x393939ff, 0x525254ff, 0x686868ff };

	public static int color(PixelBody b, int x, int y)
	{
		Material m = b.get(x, y);
		if(m == Material.EMPTY)
		{
			return 0;
		}
		int paint = b.getPaint(x, y);
		if(paint != 0)
		{
			return paint;
		}
		int depth = depth(b, x, y);
		switch(m)
		{
			case REACTOR:
				return inside(b, x, y) ? 0x62e5f7ff : 0x6797ccff;
			case ENGINE:
				return depth == 0 ? 0x10164aff : depth == 1 ? 0x1c2668ff : 0x2c3c8cff;
			case WEAPON:
				return depth == 0 ? 0x3a1c1cff : 0x6e3434ff;
			case LIFE_SUPPORT:
				return depth == 0 ? 0x1c332cff : 0x3f6a5aff;
			case ICE:
				return rock(b, x, y, depth, 0x52707cff);
			case CARBON:
				return rock(b, x, y, depth, 0x2a2a2eff);
			case SILICATE:
				return rock(b, x, y, depth, 0x51241cff);
			case IRON_NICKEL:
				return rock(b, x, y, depth, 0x6a5450ff);
			case DECK:
				return depth == 0 ? 0x393939ff : (x + y) % 5 == 0 ? 0x525254ff : 0x454547ff;
			case DOCK:
				return 0xe8d24aff;
			case REFINERY:
				return depth == 0 ? 0x6a3c18ff : 0xe08a2cff;
			case SHIPYARD:
				return depth == 0 ? 0x2c4466ff : 0x6797ccff;
			default:
				int base = HULL[depth];
				// light comes from above
				if(depth > 0 && b.get(x, y + 2) == Material.EMPTY) base = shade(base, 14);
				int glow = reactorDistance(b, x, y);
				return glow == 1 ? mix(base, 0x70709cff, 0.75f) : glow == 2 ? mix(base, 0x6c6c86ff, 0.45f) : base;
		}
	}

	// like Asteroids.png: a pale rim, a dark mottled face and small craters
	private static int rock(PixelBody b, int x, int y, int depth, int color)
	{
		int grain = (int) (AsteroidForge.corner(x, y, 17) * 20) - 10;
		if(depth == 0)
		{
			// lit from the upper left
			boolean lit = b.get(x, y + 1) == Material.EMPTY || b.get(x - 1, y) == Material.EMPTY;
			return shade(mix(color, 0xabababff, lit ? 0.85f : 0.35f), grain);
		}
		// one crater to a patch, at a spot picked by the patch
		int px = x / 7, py = y / 7;
		if(AsteroidForge.corner(px, py, 5) < 0.7f)
		{
			int dx = x - (px * 7 + 2 + (int) (AsteroidForge.corner(px, py, 6) * 3));
			int dy = y - (py * 7 + 2 + (int) (AsteroidForge.corner(px, py, 8) * 3));
			int d = dx * dx + dy * dy;
			if(d <= 2) return 0x120d0dff;
			if(d <= 5 && dy < 0) return shade(color, 40);
		}
		return shade(mix(0x120d0dff, color, depth == 1 ? 0.9f : 0.7f), grain);
	}

	// 0 on the outline of the ship, up to 3 well inside it
	private static int depth(PixelBody b, int x, int y)
	{
		for(int r = 1; r <= 3; r++)
		{
			if(b.get(x - r, y) == Material.EMPTY || b.get(x + r, y) == Material.EMPTY
					|| b.get(x, y - r) == Material.EMPTY || b.get(x, y + r) == Material.EMPTY)
			{
				return r - 1;
			}
		}
		return 3;
	}

	// surrounded by more of the same part
	private static boolean inside(PixelBody b, int x, int y)
	{
		Material m = b.get(x, y);
		return b.get(x - 1, y) == m && b.get(x + 1, y) == m && b.get(x, y - 1) == m && b.get(x, y + 1) == m;
	}

	// 1 or 2 when a reactor is that close, otherwise 3
	private static int reactorDistance(PixelBody b, int x, int y)
	{
		int best = 3;
		for(int dy = -2; dy <= 2; dy++)
		{
			for(int dx = -2; dx <= 2; dx++)
			{
				if(b.get(x + dx, y + dy) == Material.REACTOR)
				{
					best = Math.min(best, Math.max(Math.abs(dx), Math.abs(dy)));
				}
			}
		}
		return best;
	}

	private static int shade(int rgba, int amount)
	{
		int r = Math.max(0, Math.min(255, (rgba >>> 24) + amount));
		int g = Math.max(0, Math.min(255, ((rgba >>> 16) & 255) + amount));
		int b = Math.max(0, Math.min(255, ((rgba >>> 8) & 255) + amount));
		return r << 24 | g << 16 | b << 8 | 255;
	}

	private static int mix(int a, int b, float t)
	{
		int out = 255;
		for(int s = 8; s <= 24; s += 8)
		{
			int from = (a >>> s) & 255, to = (b >>> s) & 255;
			out |= (int) (from + (to - from) * t) << s;
		}
		return out;
	}
}
