package com.mygdx.game.body;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ship designs on disk, one text file per ship. Each pixel is one letter, so a file can be read
 * and fixed by hand, and adding materials never breaks old saves.
 */
public class ShipStore
{
	private static final String EXTENSION = ".ship";

	private final File folder;

	public ShipStore(File folder)
	{
		this.folder = folder;
	}

	/** A name that is safe to use as a file name, or "" if nothing usable is left. */
	public static String cleanName(String name)
	{
		String clean = name.replaceAll("[^A-Za-z0-9 _-]", "").trim();
		return clean.length() > 32 ? clean.substring(0, 32).trim() : clean;
	}

	public List<String> list()
	{
		List<String> names = new ArrayList<String>();
		String[] files = folder.list();
		if(files != null)
		{
			for(String f : files)
			{
				if(f.endsWith(EXTENSION)) names.add(f.substring(0, f.length() - EXTENSION.length()));
			}
		}
		Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
		return names;
	}

	public boolean exists(String name)
	{
		return file(name).exists();
	}

	public void save(String name, PixelBody ship) throws IOException
	{
		if(!folder.isDirectory() && !folder.mkdirs())
		{
			throw new IOException("Could not create " + folder);
		}
		List<String> rows = new ArrayList<String>();
		// top row first, so the file looks like the ship
		for(int y = ship.height - 1; y >= 0; y--)
		{
			StringBuilder row = new StringBuilder();
			for(int x = 0; x < ship.width; x++)
			{
				row.append(ship.get(x, y).code);
			}
			rows.add(row.toString());
		}
		// then the painted pixels: paint x y color
		for(int y = 0; y < ship.height; y++)
		{
			for(int x = 0; x < ship.width; x++)
			{
				if(ship.getPaint(x, y) != 0)
				{
					rows.add(String.format("paint %d %d %08x", x, y, ship.getPaint(x, y)));
				}
			}
		}
		Files.write(file(name).toPath(), rows, StandardCharsets.UTF_8);
	}

	public PixelBody load(String name) throws IOException
	{
		return parse(name, Files.readAllLines(file(name).toPath(), StandardCharsets.UTF_8));
	}

	/** Reads the lines of a ship file; the name is only used in error messages. */
	public static PixelBody parse(String name, List<String> lines) throws IOException
	{
		List<String> rows = new ArrayList<String>(), paint = new ArrayList<String>();
		for(String line : lines)
		{
			(line.startsWith("paint ") ? paint : rows).add(line);
		}
		int width = 0;
		for(String row : rows)
		{
			width = Math.max(width, row.length());
		}
		if(width == 0)
		{
			throw new IOException(name + " is empty");
		}
		PixelBody ship = new PixelBody(width, rows.size());
		for(int y = 0; y < rows.size(); y++)
		{
			String row = rows.get(rows.size() - 1 - y);
			for(int x = 0; x < row.length(); x++)
			{
				ship.set(x, y, Material.fromCode(row.charAt(x)));
			}
		}
		for(String line : paint)
		{
			String[] p = line.split(" ");
			try
			{
				ship.setPaint(Integer.parseInt(p[1]), Integer.parseInt(p[2]), (int) Long.parseLong(p[3], 16));
			}
			catch(RuntimeException e)
			{
				throw new IOException(name + " has a bad line: " + line, e);
			}
		}
		ship.recenter();
		return ship;
	}

	/** Adds a ship file with this text, unless there is already one by that name. */
	public void addIfMissing(String name, String text) throws IOException
	{
		if(!exists(name) && (folder.isDirectory() || folder.mkdirs()))
		{
			Files.write(file(name).toPath(), text.getBytes(StandardCharsets.UTF_8));
		}
	}

	private File file(String name)
	{
		return new File(folder, name + EXTENSION);
	}
}
