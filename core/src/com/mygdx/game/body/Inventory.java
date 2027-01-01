package com.mygdx.game.body;

/** What the player is carrying: raw ore by the pixel, and refined stock. */
public class Inventory
{
	private final int[] ore = new int[Material.values().length];
	private final int[] stock = new int[Resource.values().length];

	public int ore(Material m)            { return ore[m.ordinal()]; }
	public void addOre(Material m, int n) { ore[m.ordinal()] += n; }
	public int stock(Resource r)          { return stock[r.ordinal()]; }
	public void add(Resource r, int n)    { stock[r.ordinal()] += n; }

	/** Turns all ore into stock, one for one. Returns how much was refined. */
	public int refine()
	{
		int total = 0;
		for(Resource r : Resource.values())
		{
			int n = ore[r.ore.ordinal()];
			stock[r.ordinal()] += n;
			ore[r.ore.ordinal()] = 0;
			total += n;
		}
		return total;
	}

	/** What one pixel of a material takes to build, in Resource order. */
	public static int[] cost(Material m)
	{
		// metal, glass, water, composite
		switch(m)
		{
			case HULL: case DOCK:                      return new int[] { 1, 0, 0, 0 };
			case DECK:                                 return new int[] { 0, 0, 0, 1 };
			case REACTOR: case WEAPON:
			case REFINERY: case SHIPYARD:              return new int[] { 1, 1, 0, 0 };
			case ENGINE:                               return new int[] { 1, 0, 1, 0 };
			case LIFE_SUPPORT:                         return new int[] { 0, 0, 1, 1 };
			default:                                   return new int[] { 0, 0, 0, 0 };
		}
	}

	public static int[] cost(PixelBody body)
	{
		int[] total = new int[Resource.values().length];
		if(body == null) return total;
		for(Material m : Material.values())
		{
			int n = body.count(m);
			int[] each = cost(m);
			for(int i = 0; i < total.length; i++)
			{
				total[i] += each[i] * n;
			}
		}
		return total;
	}

	/** Pays the price less what is traded in, which may pay some back. Nothing changes if it is too dear. */
	public boolean trade(int[] price, int[] tradeIn)
	{
		for(int i = 0; i < stock.length; i++)
		{
			if(price[i] - tradeIn[i] > stock[i]) return false;
		}
		for(int i = 0; i < stock.length; i++)
		{
			stock[i] -= price[i] - tradeIn[i];
		}
		return true;
	}
}
