package com.mygdx.game.body;

/**
 * A space station: one grid of pixels. Outside, each pixel is a pixel of the station in space;
 * inside, each is a floor tile, wall or machine you can walk around.
 */
public class Station
{
	public static final int SIZE = 96;
	/** A refinery or shipyard needs this many pixels to work. */
	public static final int MACHINE_SIZE = 4;

	public final int sectorX, sectorY;
	/** Where the middle of the grid sits in its sector. */
	public final float anchorX, anchorY;
	public final boolean home;
	public final PixelBody grid;

	public Station(int sectorX, int sectorY, float anchorX, float anchorY, boolean home, PixelBody grid)
	{
		this.sectorX = sectorX;
		this.sectorY = sectorY;
		this.anchorX = anchorX;
		this.anchorY = anchorY;
		this.home = home;
		this.grid = grid;
		settle();
	}

	// keeps grid cell (SIZE/2, SIZE/2) on the anchor, wherever the center of mass is
	private void settle()
	{
		grid.recenter();
		grid.x = anchorX + grid.centerX() - SIZE / 2;
		grid.y = anchorY + grid.centerY() - SIZE / 2;
	}

	public static boolean walkable(Material m)
	{
		return m == Material.DECK || m == Material.DOCK;
	}

	/** Places a pixel next to what is already there, paying for it. Returns why not, or null. */
	public String place(int x, int y, Material m, Inventory inventory)
	{
		if(home) return "This station can't be modified.";
		if(x < 0 || y < 0 || x >= SIZE || y >= SIZE) return "That is as far as a station can go.";
		if(grid.get(x, y) != Material.EMPTY) return "Something is already there.";
		if(grid.get(x - 1, y) == Material.EMPTY && grid.get(x + 1, y) == Material.EMPTY
				&& grid.get(x, y - 1) == Material.EMPTY && grid.get(x, y + 1) == Material.EMPTY)
		{
			return "It has to touch the station.";
		}
		if(!inventory.trade(Inventory.cost(m), new int[Resource.values().length])) return "Not enough refined material.";
		grid.set(x, y, m);
		settle();
		return null;
	}

	/** Takes a pixel out and gives its material back. Returns why not, or null. */
	public String remove(int x, int y, Inventory inventory)
	{
		if(home) return "This station can't be modified.";
		Material m = grid.get(x, y);
		if(m == Material.EMPTY) return null;
		if(m == Material.DOCK) return "The dock is your way out.";
		grid.set(x, y, Material.EMPTY);
		if(grid.pieceCount() > 1)
		{
			grid.set(x, y, m);
			return "That would break the station apart.";
		}
		int[] back = Inventory.cost(m);
		Resource[] all = Resource.values();
		for(int i = 0; i < all.length; i++)
		{
			inventory.add(all[i], back[i]);
		}
		settle();
		return null;
	}

	/** A small open platform with a dock, to start a new station from. */
	public static PixelBody seed()
	{
		PixelBody g = new PixelBody(SIZE, SIZE);
		fill(g, 46, 46, 5, 5, Material.DECK);
		g.set(48, 46, Material.DOCK);
		return g;
	}

	/** The station in the starting sector. */
	public static Station home(int sectorX, int sectorY, float anchorX, float anchorY)
	{
		PixelBody g = new PixelBody(SIZE, SIZE);
		int c = SIZE / 2;
		for(int y = 0; y < SIZE; y++)
		{
			for(int x = 0; x < SIZE; x++)
			{
				// an octagon
				int dx = Math.abs(x - c), dy = Math.abs(y - c);
				int reach = Math.max(Math.max(dx, dy), (dx + dy) * 7 / 10);
				if(reach <= 20) g.set(x, y, reach >= 19 ? Material.HULL : Material.DECK);
			}
		}
		fill(g, c - 2, c - 2, 5, 5, Material.REACTOR);
		fill(g, c - 14, c - 2, 4, 5, Material.REFINERY);
		fill(g, c + 11, c - 2, 4, 5, Material.SHIPYARD);
		fill(g, c - 3, c + 12, 7, 3, Material.LIFE_SUPPORT);
		fill(g, c - 2, c - 18, 5, 1, Material.DOCK);
		return new Station(sectorX, sectorY, anchorX, anchorY, true, g);
	}

	private static void fill(PixelBody b, int x, int y, int w, int h, Material m)
	{
		for(int cy = y; cy < y + h; cy++)
		{
			for(int cx = x; cx < x + w; cx++)
			{
				b.set(cx, cy, m);
			}
		}
	}
}
