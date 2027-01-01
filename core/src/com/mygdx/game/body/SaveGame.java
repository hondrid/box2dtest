package com.mygdx.game.body;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Keeps where you are, what you carry and the stations you have built. Asteroids are not saved. */
public class SaveGame
{
	private final File folder;
	private final ShipStore stations;

	public SaveGame(File folder)
	{
		this.folder = folder;
		this.stations = new ShipStore(new File(folder, "stations"));
	}

	public void save(AsteroidField field) throws IOException
	{
		if(!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Could not create " + folder);
		List<String> lines = new ArrayList<String>();
		lines.add("at " + field.sectorX() + " " + field.sectorY() + " " + field.ship.x + " " + field.ship.y);
		for(Material m : Material.values())
		{
			if(field.inventory.ore(m) > 0) lines.add("ore " + m.name() + " " + field.inventory.ore(m));
		}
		for(Resource r : Resource.values())
		{
			lines.add("stock " + r.name() + " " + field.inventory.stock(r));
		}
		for(Station s : field.stations.values())
		{
			if(s.home) continue;
			String name = s.sectorX + "_" + s.sectorY;
			stations.save(name, s.grid);
			lines.add("station " + s.sectorX + " " + s.sectorY + " " + s.anchorX + " " + s.anchorY);
		}
		Files.write(new File(folder, "game.txt").toPath(), lines, StandardCharsets.UTF_8);
	}

	/** Puts a saved game back into a newly made field. Does nothing if there is none. */
	public void load(AsteroidField field) throws IOException
	{
		File file = new File(folder, "game.txt");
		if(!file.exists()) return;
		for(String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8))
		{
			String[] p = line.split(" ");
			try
			{
				if(p[0].equals("ore")) field.inventory.addOre(Material.valueOf(p[1]), Integer.parseInt(p[2]));
				else if(p[0].equals("stock")) field.inventory.add(Resource.valueOf(p[1]), Integer.parseInt(p[2]));
				else if(p[0].equals("station"))
				{
					int sx = Integer.parseInt(p[1]), sy = Integer.parseInt(p[2]);
					field.addStation(new Station(sx, sy, Float.parseFloat(p[3]), Float.parseFloat(p[4]), false,
							stations.load(sx + "_" + sy)));
				}
				else if(p[0].equals("at"))
				{
					field.jumpTo(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Float.parseFloat(p[3]), Float.parseFloat(p[4]));
				}
			}
			catch(RuntimeException e)
			{
				throw new IOException("Bad line in saved game: " + line, e);
			}
		}
	}
}
