package com.mygdx.game.body;

import java.util.ArrayList;
import java.util.List;

/**
 * Anything built out of pixels: a ship, a piece of debris, later a station or an asteroid.
 * Cell (0,0) is the bottom left. This class has no graphics in it; PixelBodyView draws it.
 */
public class PixelBody
{
	/** World units along one side of a cell: one pixel, like the rest of the game's art. */
	public static final float CELL = 1f;

	public final int width, height;
	private final byte[] cells;
	// visual layer: a hand picked color per pixel, 0 for automatic
	private final int[] paint;

	/** World position of the center of mass. */
	public float x, y;
	public float vx, vy;
	/** Radians, counter clockwise. */
	public float angle, spin;

	// center of mass, in cells
	private float comX, comY;
	private int size;
	private int version;

	public PixelBody(int width, int height)
	{
		this.width = width;
		this.height = height;
		cells = new byte[width * height];
		paint = new int[width * height];
	}

	public Material get(int cx, int cy)
	{
		if(cx < 0 || cy < 0 || cx >= width || cy >= height)
		{
			return Material.EMPTY;
		}
		return Material.of(cells[cy * width + cx]);
	}

	/** For building a body. Call recenter() when done. */
	public void set(int cx, int cy, Material m)
	{
		if(cx < 0 || cy < 0 || cx >= width || cy >= height)
		{
			return;
		}
		int i = cy * width + cx;
		if(cells[i] == 0 && m != Material.EMPTY) size++;
		if(cells[i] != 0 && m == Material.EMPTY) size--;
		cells[i] = (byte) m.ordinal();
		if(m == Material.EMPTY) paint[i] = 0;
		version++;
	}

	public int getPaint(int cx, int cy)
	{
		return cx < 0 || cy < 0 || cx >= width || cy >= height ? 0 : paint[cy * width + cx];
	}

	/** Only existing pixels can be painted. */
	public void setPaint(int cx, int cy, int rgba)
	{
		if(get(cx, cy) != Material.EMPTY)
		{
			paint[cy * width + cx] = rgba;
			version++;
		}
	}

	public int size()            { return size; }
	/** Goes up whenever a pixel changes. */
	public int version()         { return version; }
	public float centerX()       { return comX; }
	public float centerY()       { return comY; }

	/** Moves the center of mass to match the pixels, without moving the pixels on screen. */
	public void recenter()
	{
		if(size == 0)
		{
			return;
		}
		float sx = 0, sy = 0;
		for(int i = 0; i < cells.length; i++)
		{
			if(cells[i] != 0)
			{
				sx += i % width + 0.5f;
				sy += i / width + 0.5f;
			}
		}
		float newX = sx / size, newY = sy / size;
		float dx = (newX - comX) * CELL, dy = (newY - comY) * CELL;
		float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
		x += dx * cos - dy * sin;
		y += dx * sin + dy * cos;
		comX = newX;
		comY = newY;
	}

	/** Puts the body's current center of mass at a world position. */
	public void place(float worldX, float worldY)
	{
		recenter();
		x = worldX;
		y = worldY;
	}

	public void update(float delta)
	{
		x += vx * delta;
		y += vy * delta;
		angle += spin * delta;
	}

	/** Erases a circle around a world position. Returns how many pixels were destroyed. */
	public int erase(float worldX, float worldY, float radiusCells)
	{
		// turn the hit into this body's own cell coordinates
		float dx = worldX - x, dy = worldY - y;
		float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
		float hx = (dx * cos + dy * sin) / CELL + comX;
		float hy = (-dx * sin + dy * cos) / CELL + comY;

		int before = size;
		for(int cy = (int) Math.floor(hy - radiusCells); cy <= hy + radiusCells; cy++)
		{
			for(int cx = (int) Math.floor(hx - radiusCells); cx <= hx + radiusCells; cx++)
			{
				float ox = cx + 0.5f - hx, oy = cy + 0.5f - hy;
				if(ox * ox + oy * oy <= radiusCells * radiusCells && get(cx, cy) != Material.EMPTY)
				{
					set(cx, cy, Material.EMPTY);
				}
			}
		}
		return before - size;
	}

	/**
	 * Returns the separate pieces this body is now in. Pixels touching by a side or a corner hold together.
	 * A body still in one piece returns itself; an empty one returns nothing.
	 */
	public List<PixelBody> split()
	{
		List<PixelBody> pieces = new ArrayList<PixelBody>();
		List<int[]> groups = groups(null);
		if(groups.size() == 1)
		{
			recenter();
			pieces.add(this);
			return pieces;
		}
		for(int[] group : groups)
		{
			int minX = width, minY = height, maxX = 0, maxY = 0;
			for(int i : group)
			{
				minX = Math.min(minX, i % width);
				maxX = Math.max(maxX, i % width);
				minY = Math.min(minY, i / width);
				maxY = Math.max(maxY, i / width);
			}
			PixelBody p = new PixelBody(maxX - minX + 1, maxY - minY + 1);
			for(int i : group)
			{
				p.set(i % width - minX, i / width - minY, Material.of(cells[i]));
				p.setPaint(i % width - minX, i / width - minY, paint[i]);
			}
			// line the piece up with where its pixels already are
			p.angle = angle;
			p.comX = comX - minX;
			p.comY = comY - minY;
			p.x = x;
			p.y = y;
			p.recenter();
			p.vx = vx;
			p.vy = vy;
			p.spin = spin;
			pieces.add(p);
		}
		return pieces;
	}

	public int pieceCount()
	{
		return groups(null).size();
	}

	public PixelBody copy()
	{
		PixelBody c = new PixelBody(width, height);
		System.arraycopy(cells, 0, c.cells, 0, cells.length);
		System.arraycopy(paint, 0, c.paint, 0, paint.length);
		c.size = size;
		c.recenter();
		return c;
	}

	/** A point in this body's cell coordinates, as a world position. */
	public float[] toWorld(float cellX, float cellY)
	{
		float dx = (cellX - comX) * CELL, dy = (cellY - comY) * CELL;
		float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
		return new float[] { x + dx * cos - dy * sin, y + dx * sin + dy * cos };
	}

	public Material materialAtWorld(float worldX, float worldY)
	{
		float dx = worldX - x, dy = worldY - y;
		float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
		return get((int) Math.floor((dx * cos + dy * sin) / CELL + comX),
				(int) Math.floor((-dx * sin + dy * cos) / CELL + comY));
	}

	/** Distance from the center of mass that is sure to cover every pixel. */
	public float reach()
	{
		return (float) Math.hypot(Math.max(comX, width - comX), Math.max(comY, height - comY)) * CELL;
	}

	/** Whether any of this body's outline pixels is inside a pixel of the other. */
	public boolean overlaps(PixelBody other)
	{
		float most = reach() + other.reach();
		if((x - other.x) * (x - other.x) + (y - other.y) * (y - other.y) > most * most)
		{
			return false;
		}
		for(int cy = 0; cy < height; cy++)
		{
			for(int cx = 0; cx < width; cx++)
			{
				if(get(cx, cy) == Material.EMPTY || (get(cx - 1, cy) != Material.EMPTY && get(cx + 1, cy) != Material.EMPTY
						&& get(cx, cy - 1) != Material.EMPTY && get(cx, cy + 1) != Material.EMPTY))
				{
					continue;
				}
				float[] p = toWorld(cx + 0.5f, cy + 0.5f);
				if(other.materialAtWorld(p[0], p[1]) != Material.EMPTY) return true;
			}
		}
		return false;
	}

	/** For each working part of this material, a spot in cell coordinates just in front (+x) of it. */
	public List<float[]> muzzles(Material m)
	{
		List<float[]> spots = new ArrayList<float[]>();
		for(int[] group : groups(m))
		{
			if(group.length < m.minPart) continue;
			int front = 0;
			float ySum = 0;
			for(int i : group)
			{
				front = Math.max(front, i % width);
				ySum += i / width + 0.5f;
			}
			spots.add(new float[] { front + 2f, ySum / group.length });
		}
		return spots;
	}

	/** A copy turned a quarter turn, so what pointed up points right. */
	public PixelBody rotatedClockwise()
	{
		PixelBody r = new PixelBody(height, width);
		for(int cy = 0; cy < height; cy++)
		{
			for(int cx = 0; cx < width; cx++)
			{
				r.set(cy, width - 1 - cx, get(cx, cy));
				r.setPaint(cy, width - 1 - cx, getPaint(cx, cy));
			}
		}
		r.recenter();
		return r;
	}

	/** How many parts of this material are big enough to work. */
	public int workingParts(Material m)
	{
		int n = 0;
		for(int[] group : groups(m))
		{
			if(group.length >= m.minPart) n++;
		}
		return n;
	}

	public int count(Material m)
	{
		int n = 0;
		for(byte c : cells)
		{
			if(c == m.ordinal()) n++;
		}
		return n;
	}

	// connected groups of cell indexes: of one material, or of any material when only is null
	private List<int[]> groups(Material only)
	{
		List<int[]> found = new ArrayList<int[]>();
		boolean[] seen = new boolean[cells.length];
		int[] queue = new int[cells.length];
		for(int start = 0; start < cells.length; start++)
		{
			if(seen[start] || !matches(start, only))
			{
				continue;
			}
			int head = 0, tail = 0;
			queue[tail++] = start;
			seen[start] = true;
			while(head < tail)
			{
				int i = queue[head++];
				for(int ny = i / width - 1; ny <= i / width + 1; ny++)
				{
					for(int nx = i % width - 1; nx <= i % width + 1; nx++)
					{
						if(nx < 0 || ny < 0 || nx >= width || ny >= height) continue;
						int n = ny * width + nx;
						if(!seen[n] && matches(n, only))
						{
							seen[n] = true;
							queue[tail++] = n;
						}
					}
				}
			}
			int[] group = new int[tail];
			System.arraycopy(queue, 0, group, 0, tail);
			found.add(group);
		}
		return found;
	}

	private boolean matches(int i, Material only)
	{
		return only == null ? cells[i] != 0 : cells[i] == only.ordinal();
	}
}
