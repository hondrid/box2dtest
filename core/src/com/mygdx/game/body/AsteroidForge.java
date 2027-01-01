package com.mygdx.game.body;

import java.util.Random;

/**
 * Grows an asteroid the way dust does: one grain at a time, drifting in and sticking to what is
 * already there. Each grain becomes a pixel. Materials come in veins.
 */
public class AsteroidForge
{
	public static final int SIZE = 64;
	private static final float VEIN = 5f; // cells

	public final PixelBody body = new PixelBody(SIZE, SIZE);
	public final AsteroidType type;
	private final Random random;
	private final int target, seed;
	private final float axisX, axisY, stretch;
	private final float lumpSize; // grows with the asteroid

	public AsteroidForge(AsteroidType type, int target, Random random)
	{
		this.type = type;
		this.target = Math.min(target, 2400);
		this.random = random;
		this.lumpSize = Math.max(3f, (float) Math.sqrt(this.target) * 0.22f);
		this.seed = random.nextInt();
		double axis = random.nextDouble() * Math.PI;
		axisX = (float) Math.cos(axis);
		axisY = (float) Math.sin(axis);
		stretch = 1f + random.nextFloat() * 0.6f;
		body.set(SIZE / 2, SIZE / 2, materialAt(SIZE / 2, SIZE / 2));
		body.recenter();
	}

	public boolean done()
	{
		return body.size() >= target;
	}

	/** Lets up to this many grains arrive. */
	public void grow(int grains)
	{
		for(int i = 0; i < grains && !done(); i++)
		{
			addGrain();
		}
		body.recenter();
	}

	private void addGrain()
	{
		int[] at = drift();
		if(at == null) return;
		// gravity: keep rolling to a lower spot while still touching, so gaps fill in
		int x = at[0], y = at[1];
		float lowest = height(x, y);
		boolean moved = true;
		while(moved)
		{
			moved = false;
			int fromX = x, fromY = y;
			for(int oy = -1; oy <= 1; oy++)
			{
				for(int ox = -1; ox <= 1; ox++)
				{
					int nx = fromX + ox, ny = fromY + oy;
					if(body.get(nx, ny) == Material.EMPTY && neighbors(nx, ny) > 0 && height(nx, ny) < lowest)
					{
						lowest = height(nx, ny);
						x = nx;
						y = ny;
						moved = true;
					}
				}
			}
		}
		body.set(x, y, materialAt(x, y));
	}

	// distance from the middle, stretched each asteroid's own way and roughened into lumps
	private float height(int x, int y)
	{
		float dx = x + 0.5f - SIZE / 2, dy = y + 0.5f - SIZE / 2;
		float u = (dx * axisX + dy * axisY) / stretch, v = -dx * axisY + dy * axisX;
		return (float) Math.sqrt(u * u + v * v) + noise(x / lumpSize, y / lumpSize, seed - 1) * lumpSize * 0.8f;
	}

	// fly in from a random direction toward a point near the middle, and stop at first contact
	private int[] drift()
	{
		double from = random.nextDouble() * Math.PI * 2;
		float x = SIZE / 2 + (float) Math.cos(from) * (SIZE / 2 - 2);
		float y = SIZE / 2 + (float) Math.sin(from) * (SIZE / 2 - 2);
		float dx = SIZE / 2 + (random.nextFloat() - 0.5f) * 14 - x;
		float dy = SIZE / 2 + (random.nextFloat() - 0.5f) * 14 - y;
		float length = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		for(int step = 0; step < SIZE * 2; step++)
		{
			int cx = (int) x, cy = (int) y;
			if(body.get(cx, cy) == Material.EMPTY && neighbors(cx, cy) > 0)
			{
				return new int[] { cx, cy };
			}
			x += dx / length * 0.5f;
			y += dy / length * 0.5f;
		}
		return null;
	}

	private int neighbors(int x, int y)
	{
		int n = 0;
		for(int oy = -1; oy <= 1; oy++)
		{
			for(int ox = -1; ox <= 1; ox++)
			{
				if((ox != 0 || oy != 0) && body.get(x + ox, y + oy) != Material.EMPTY) n++;
			}
		}
		return n;
	}

	private Material materialAt(int x, int y)
	{
		// the material whose own noise field is strongest here, weighted by how common it should be
		Material best = type.materials[0];
		float bestScore = -1;
		for(int i = 0; i < type.materials.length; i++)
		{
			// two sizes of noise, so veins have ragged edges
			float score = (noise(x / VEIN, y / VEIN, seed + i * 7919) * 0.7f
					+ noise(x / 2.5f, y / 2.5f, seed + i * 104729) * 0.3f) * (0.35f + type.amounts[i]);
			if(score > bestScore)
			{
				bestScore = score;
				best = type.materials[i];
			}
		}
		return best;
	}

	// smooth random values between 0 and 1
	private static float noise(float x, float y, int seed)
	{
		int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
		float tx = x - x0, ty = y - y0;
		tx = tx * tx * (3 - 2 * tx);
		ty = ty * ty * (3 - 2 * ty);
		float a = corner(x0, y0, seed), b = corner(x0 + 1, y0, seed);
		float c = corner(x0, y0 + 1, seed), d = corner(x0 + 1, y0 + 1, seed);
		return a + (b - a) * tx + (c - a + (a - b + d - c) * tx) * ty;
	}

	static float corner(int x, int y, int seed)
	{
		int h = x * 374761393 + y * 668265263 + seed * 1440662683;
		h = (h ^ (h >>> 13)) * 1274126177;
		return ((h ^ (h >>> 16)) & 0xffff) / 65535f;
	}
}
