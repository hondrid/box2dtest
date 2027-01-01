package com.mygdx.game.body;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Everything that happens in the asteroid field: flying, shooting, breaking rock and collecting it. */
public class AsteroidField
{
	private static final int HOME_X = 500, HOME_Y = 500;
	// no asteroids form this close to a station
	private static final float CLEAR = 110f;
	/** A sector is one screen, as in the rest of the game. */
	public static final float WIDTH = 1920f, HEIGHT = 1080f;
	private static final int ROCKS_PER_SECTOR = 50;
	private static final float SHOT_SPEED = 420f, SHOT_LIFE = 0.45f, COOLDOWN = 0.18f, BLAST = 2f;
	private static final float MAX_SPEED = 120f;
	// how far past the ship ore is pulled in from
	private static final float MAGNET = 40f, GRAINS_PER_SECOND = 8f;

	public static class Rock
	{
		public final PixelBody body;
		public final AsteroidType type;
		private AsteroidForge forge; // null once fully formed or broken
		private float pending;

		private Rock(PixelBody body, AsteroidType type, AsteroidForge forge)
		{
			this.body = body;
			this.type = type;
			this.forge = forge;
		}

		public boolean forming() { return forge != null; }
	}

	public static class Shot
	{
		public float x, y, vx, vy, life = SHOT_LIFE;
	}

	/** A loose lump of mined material. */
	public static class Ore
	{
		public float x, y, vx, vy;
		public Material material;
		public int amount;
	}

	public PixelBody ship;
	public final Inventory inventory = new Inventory();
	public final Map<String, Station> stations = new HashMap<String, Station>();
	/** The rocks in the sector the ship is in. */
	public List<Rock> rocks;
	private final Map<String, List<Rock>> sectors = new HashMap<String, List<Rock>>();
	private int sectorX = HOME_X, sectorY = HOME_Y;
	public final List<Shot> shots = new ArrayList<Shot>();
	public final List<Ore> ore = new ArrayList<Ore>();
	private final Random random;
	private int enginePixels;
	private boolean powered;
	private List<float[]> guns;
	private float cooldown;

	public AsteroidField(PixelBody ship, Random random)
	{
		this.ship = ship;
		this.random = random;
		ship.x = WIDTH / 2;
		ship.y = HEIGHT / 2;
		ship.vx = ship.vy = ship.angle = ship.spin = 0;
		readShip();
		addStation(Station.home(HOME_X, HOME_Y, WIDTH / 2 - 110, HEIGHT / 2));
		enterSector();
	}

	/** Swaps in a newly built ship, where the old one was. */
	public void setShip(PixelBody next)
	{
		next.x = ship.x;
		next.y = ship.y;
		next.angle = ship.angle;
		next.vx = next.vy = next.spin = 0;
		ship = next;
		readShip();
	}

	private void readShip()
	{
		powered = ship.workingParts(Material.REACTOR) > 0;
		enginePixels = ship.workingParts(Material.ENGINE) > 0 ? ship.count(Material.ENGINE) : 0;
		guns = ship.muzzles(Material.WEAPON);
	}

	public void addStation(Station s)
	{
		stations.put(s.sectorX + "," + s.sectorY, s);
		// clear the space around it
		List<Rock> here = sectors.get(s.sectorX + "," + s.sectorY);
		if(here != null)
		{
			for(Iterator<Rock> it = here.iterator(); it.hasNext();)
			{
				Rock r = it.next();
				if(Math.hypot(r.body.x - s.anchorX, r.body.y - s.anchorY) < CLEAR) it.remove();
			}
		}
	}

	/** The station in this sector, or null. */
	public Station station()
	{
		return stations.get(sectorX + "," + sectorY);
	}

	public boolean canDock()
	{
		Station s = station();
		return s != null && Math.hypot(ship.x - s.grid.x, ship.y - s.grid.y) < s.grid.reach() + 90;
	}

	/** Builds the start of a station where the ship is. Returns why not, or null. */
	public String startStation()
	{
		if(station() != null) return "This sector already has a station.";
		PixelBody seed = Station.seed();
		int[] price = Inventory.cost(seed);
		if(!inventory.trade(price, new int[price.length]))
		{
			return "Starting a station takes " + price[0] + " metal and " + price[3] + " composite.";
		}
		addStation(new Station(sectorX, sectorY, ship.x, ship.y, false, seed));
		return null;
	}

	public void jumpTo(int sx, int sy, float x, float y)
	{
		sectorX = sx;
		sectorY = sy;
		ship.x = x;
		ship.y = y;
		shots.clear();
		ore.clear();
		enterSector();
	}

	public int sectorX()  { return sectorX; }
	public int sectorY()  { return sectorY; }
	public float speed()  { return (float) Math.hypot(ship.vx, ship.vy); }

	public boolean canFly()   { return powered && enginePixels > 0; }
	public boolean canShoot() { return powered && !guns.isEmpty(); }

	// sectors are made the first time they are visited and remembered after that
	private void enterSector()
	{
		String key = sectorX + "," + sectorY;
		rocks = sectors.get(key);
		if(rocks == null)
		{
			rocks = new ArrayList<Rock>();
			sectors.put(key, rocks);
			// one still forming, where the growing asteroid has always been
			add(new AsteroidForge(AsteroidType.pick(random.nextFloat()), 900, random), 60, WIDTH / 2 + 128, HEIGHT / 2 + 128);
			for(int i = 0; i < ROCKS_PER_SECTOR; i++)
			{
				int target = random.nextFloat() < 0.08f ? 1200 + random.nextInt(900) : 250 + random.nextInt(500);
				AsteroidForge forge = new AsteroidForge(AsteroidType.pick(random.nextFloat()), target, random);
				for(int tries = 0; tries < 40; tries++)
				{
					float x = 32 + random.nextFloat() * (WIDTH - 64), y = 32 + random.nextFloat() * (HEIGHT - 64);
					Station s = station();
					if(clearOfRocks(x, y) && Math.hypot(x - ship.x, y - ship.y) > 110
							&& (s == null || Math.hypot(x - s.anchorX, y - s.anchorY) > CLEAR + 30))
					{
						add(forge, Integer.MAX_VALUE, x, y);
						break;
					}
				}
			}
		}
	}

	private void add(AsteroidForge forge, int grains, float x, float y)
	{
		forge.grow(grains);
		Rock rock = new Rock(forge.body, forge.type, forge.done() ? null : forge);
		rock.body.x = x;
		rock.body.y = y;
		rock.body.vx = (random.nextFloat() - 0.5f) * 5;
		rock.body.vy = (random.nextFloat() - 0.5f) * 5;
		rock.body.spin = (random.nextFloat() - 0.5f) * 0.2f;
		rocks.add(rock);
	}

	private boolean clearOfRocks(float x, float y)
	{
		for(Rock r : rocks)
		{
			if(Math.hypot(r.body.x - x, r.body.y - y) < 80) return false;
		}
		return true;
	}

	// flying off one side of the screen comes out the other side of the next sector
	private void changeSectors()
	{
		int dx = ship.x < 0 ? -1 : ship.x > WIDTH ? 1 : 0;
		int dy = ship.y < 0 ? -1 : ship.y > HEIGHT ? 1 : 0;
		if(dx == 0 && dy == 0) return;
		sectorX += dx;
		sectorY += dy;
		ship.x -= dx * WIDTH;
		ship.y -= dy * HEIGHT;
		shots.clear();
		ore.clear();
		enterSector();
	}

	/** thrust and turn are between -1 and 1; turn is counter clockwise. */
	public void update(float delta, float thrust, float turn, boolean firing)
	{
		fly(delta, thrust, turn);
		cooldown -= delta;
		if(firing && cooldown <= 0 && canShoot())
		{
			fire();
			cooldown = COOLDOWN;
		}
		changeSectors();
		for(Rock r : rocks)
		{
			r.body.update(delta);
			r.body.x = (r.body.x + WIDTH) % WIDTH;
			r.body.y = (r.body.y + HEIGHT) % HEIGHT;
			Station s = station();
			if(s != null)
			{
				// drifting rock turns away from the station
				float dx = r.body.x - s.grid.x, dy = r.body.y - s.grid.y;
				if(Math.hypot(dx, dy) < s.grid.reach() + r.body.reach() && r.body.vx * dx + r.body.vy * dy < 0)
				{
					r.body.vx = -r.body.vx;
					r.body.vy = -r.body.vy;
				}
			}
			if(r.forge != null)
			{
				r.pending += delta * GRAINS_PER_SECOND;
				if(r.pending >= 1)
				{
					r.forge.grow((int) r.pending);
					r.pending -= (int) r.pending;
					if(r.forge.done()) r.forge = null;
				}
			}
		}
		moveShots(delta);
		moveOre(delta);
	}

	private void fly(float delta, float thrust, float turn)
	{
		float oldX = ship.x, oldY = ship.y, oldAngle = ship.angle;
		// more engine for the weight means quicker
		float power = canFly() ? Math.min(1f, enginePixels * 12f / ship.size()) : 0;
		ship.vx += (float) Math.cos(ship.angle) * thrust * 70 * power * delta;
		ship.vy += (float) Math.sin(ship.angle) * thrust * 70 * power * delta;
		float keep = 1f - 0.25f * delta;
		float fast = speed();
		if(fast > MAX_SPEED) keep *= MAX_SPEED / fast;
		ship.vx *= keep;
		ship.vy *= keep;
		ship.spin = turn * (canFly() ? 1f + power : 0);
		ship.update(delta);

		Rock hit = touching();
		if(hit != null)
		{
			// bounce off
			ship.x = oldX;
			ship.y = oldY;
			ship.angle = oldAngle;
			ship.vx = -ship.vx * 0.4f + hit.body.vx;
			ship.vy = -ship.vy * 0.4f + hit.body.vy;
			if(touching() != null)
			{
				float dx = ship.x - hit.body.x, dy = ship.y - hit.body.y;
				float length = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
				ship.x += dx / length * PixelBody.CELL;
				ship.y += dy / length * PixelBody.CELL;
			}
		}
	}

	// the first rock sharing space with the ship, or null
	private Rock touching()
	{
		for(Rock r : rocks)
		{
			if(ship.overlaps(r.body)) return r;
		}
		return null;
	}

	private void fire()
	{
		float cos = (float) Math.cos(ship.angle), sin = (float) Math.sin(ship.angle);
		for(float[] gun : guns)
		{
			float[] at = ship.toWorld(gun[0], gun[1]);
			Shot s = new Shot();
			s.x = at[0];
			s.y = at[1];
			s.vx = cos * SHOT_SPEED + ship.vx;
			s.vy = sin * SHOT_SPEED + ship.vy;
			shots.add(s);
		}
	}

	private void moveShots(float delta)
	{
		for(Iterator<Shot> it = shots.iterator(); it.hasNext();)
		{
			Shot s = it.next();
			// small steps, so a fast shot cannot skip over a thin bit of rock
			int steps = 1 + (int) (Math.hypot(s.vx, s.vy) * delta / (PixelBody.CELL / 2));
			boolean spent = false;
			for(int i = 0; i < steps && !spent; i++)
			{
				s.x += s.vx * delta / steps;
				s.y += s.vy * delta / steps;
				spent = mine(s.x, s.y);
			}
			s.life -= delta;
			if(spent || s.life <= 0) it.remove();
		}
	}

	/** Blasts the rock at a world position, if there is one. */
	public boolean mine(float x, float y)
	{
		for(int i = 0; i < rocks.size(); i++)
		{
			Rock rock = rocks.get(i);
			if(rock.body.materialAtWorld(x, y) == Material.EMPTY) continue;

			int[] before = tally(rock.body);
			rock.body.erase(x, y, BLAST);
			int[] after = tally(rock.body);
			for(Material m : Material.values())
			{
				int gone = before[m.ordinal()] - after[m.ordinal()];
				if(m != Material.EMPTY && gone > 0) drop(x, y, m, gone);
			}

			List<PixelBody> pieces = rock.body.split();
			if(pieces.size() != 1 || pieces.get(0) != rock.body)
			{
				rocks.remove(i);
				for(PixelBody p : pieces)
				{
					// crumbs are collected as they are
					if(p.size() < 12)
					{
						int[] crumbs = tally(p);
						for(Material m : Material.values())
						{
							if(m != Material.EMPTY && crumbs[m.ordinal()] > 0) drop(p.x, p.y, m, crumbs[m.ordinal()]);
						}
						continue;
					}
					float dx = p.x - x, dy = p.y - y;
					float length = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
					p.vx += dx / length * 6;
					p.vy += dy / length * 6;
					rocks.add(new Rock(p, rock.type, null));
				}
			}
			return true;
		}
		return false;
	}

	private static int[] tally(PixelBody b)
	{
		int[] n = new int[Material.values().length];
		for(int y = 0; y < b.height; y++)
		{
			for(int x = 0; x < b.width; x++)
			{
				n[b.get(x, y).ordinal()]++;
			}
		}
		return n;
	}

	private void drop(float x, float y, Material m, int amount)
	{
		Ore o = new Ore();
		o.x = x;
		o.y = y;
		o.vx = (random.nextFloat() - 0.5f) * 24;
		o.vy = (random.nextFloat() - 0.5f) * 24;
		o.material = m;
		o.amount = amount;
		ore.add(o);
	}

	private void moveOre(float delta)
	{
		for(Iterator<Ore> it = ore.iterator(); it.hasNext();)
		{
			Ore o = it.next();
			float dx = ship.x - o.x, dy = ship.y - o.y;
			float distance = (float) Math.sqrt(dx * dx + dy * dy);
			if(distance < ship.reach() * 0.5f + 4)
			{
				inventory.addOre(o.material, o.amount);
				it.remove();
				continue;
			}
			if(distance < ship.reach() + MAGNET)
			{
				o.vx = dx / distance * 160;
				o.vy = dy / distance * 160;
			}
			else
			{
				o.vx *= 1f - delta;
				o.vy *= 1f - delta;
			}
			o.x += o.vx * delta;
			o.y += o.vy * delta;
		}
	}
}
