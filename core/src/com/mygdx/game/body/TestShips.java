package com.mygdx.game.body;

/** A hand built ship to shoot at until the editor can make one. */
public final class TestShips
{
	public static PixelBody fighter()
	{
		PixelBody s = new PixelBody(49, 56);
		// nose and fuselage
		for(int y = 40; y < 56; y++)
		{
			int half = (55 - y) * 8 / 15 + 1;
			fill(s, 24 - half, y, half * 2 + 1, 1, Material.HULL);
		}
		fill(s, 15, 8, 19, 32, Material.HULL);
		// wings on thin struts, so they can be shot off
		fill(s, 7, 20, 8, 3, Material.HULL);
		fill(s, 34, 20, 8, 3, Material.HULL);
		fill(s, 0, 12, 7, 20, Material.HULL);
		fill(s, 42, 12, 7, 20, Material.HULL);

		fill(s, 20, 20, 9, 9, Material.REACTOR);
		fill(s, 21, 36, 7, 7, Material.LIFE_SUPPORT);
		fill(s, 16, 2, 6, 7, Material.ENGINE);
		fill(s, 27, 2, 6, 7, Material.ENGINE);
		fill(s, 2, 30, 3, 10, Material.WEAPON);
		fill(s, 44, 30, 3, 10, Material.WEAPON);
		s.recenter();
		// drawn nose up above; the front of a ship is to the right
		return s.rotatedClockwise();
	}

	private static void fill(PixelBody s, int x, int y, int w, int h, Material m)
	{
		for(int cy = y; cy < y + h; cy++)
		{
			for(int cx = x; cx < x + w; cx++)
			{
				s.set(cx, cy, m);
			}
		}
	}
}
