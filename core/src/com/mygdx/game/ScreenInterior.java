package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.game.body.AsteroidField;
import com.mygdx.game.body.InteriorArt;
import com.mygdx.game.body.Inventory;
import com.mygdx.game.body.Material;
import com.mygdx.game.body.Resource;
import com.mygdx.game.body.Station;

/** Inside a station: walk around, use its machines and build onto it. */
public class ScreenInterior extends ScreenBase
{
	private static final int TILE = InteriorArt.TILE;
	private static final float SPEED = 140f, HALF = 7f;
	/** How far from yourself you can build, in tiles. */
	private static final int BUILD_REACH = 6;
	private static final Material[] PALETTE = { Material.DECK, Material.HULL, Material.REFINERY,
			Material.SHIPYARD, Material.REACTOR, Material.LIFE_SUPPORT };
	private static final String[] NAMES = { "Deck", "Wall", "Refinery", "Shipyard", "Reactor", "Life support" };
	private static final int SLOT = 150, BAR_X = 510, BAR_Y = 24;

	private final MainApp g;
	private final OrthographicCamera view = new OrthographicCamera(MainApp.rwidth, MainApp.rheight);
	private final Color scratch = new Color();
	private final InteriorArt.Sink sink;
	private Station station;
	private float px, py;
	private boolean up, down, left, right, facingLeft;
	private int selected;
	private String message = "";
	private float messageTime;

	public ScreenInterior(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
		sink = new InteriorArt.Sink()
		{
			@Override
			public void rect(float x, float y, float w, float h, int rgba)
			{
				Color.rgba8888ToColor(scratch, rgba);
				g.shape.setColor(scratch);
				g.shape.rect(x, y, w, h);
			}
		};
	}

	/** Comes in through the dock. */
	public void enter(Station s)
	{
		station = s;
		selected = 0;
		message = "";
		setKeys(false, false, false, false);
		int found = 0;
		float sx = 0, sy = 0;
		for(int y = 0; y < Station.SIZE; y++)
		{
			for(int x = 0; x < Station.SIZE; x++)
			{
				if(s.grid.get(x, y) == Material.DOCK)
				{
					sx += x + 0.5f;
					sy += y + 0.5f;
					found++;
				}
			}
		}
		px = sx / found * TILE;
		py = sy / found * TILE;
		follow();
	}

	public float playerY()   { return py; }
	public int tileX()       { return (int) (px / TILE); }
	public int tileY()       { return (int) (py / TILE); }
	public String message()  { return messageTime > 0 ? message : ""; }

	/** Puts the player in the middle of a tile. */
	public void place(int x, int y)
	{
		px = (x + 0.5f) * TILE;
		py = (y + 0.5f) * TILE;
		follow();
	}

	/** Where on screen (mouse coordinates) the middle of a tile is. */
	public Vector3 screenOf(int x, int y)
	{
		Vector3 p = view.project(new Vector3((x + 0.5f) * TILE, (y + 0.5f) * TILE, 0));
		p.y = Gdx.graphics.getHeight() - p.y;
		return p;
	}

	public void setKeys(boolean up, boolean down, boolean left, boolean right)
	{
		this.up = up;
		this.down = down;
		this.left = left;
		this.right = right;
	}

	public void select(int i)
	{
		if(i >= 0 && i < PALETTE.length) selected = i;
	}

	private void say(String text)
	{
		message = text;
		messageTime = 4f;
	}

	/** Leaves, or works whatever machine is next to you. */
	public void use()
	{
		int x = tileX(), y = tileY();
		if(station.grid.get(x, y) == Material.DOCK)
		{
			g.triggerAction("undock");
			return;
		}
		for(int oy = -1; oy <= 1; oy++)
		{
			for(int ox = -1; ox <= 1; ox++)
			{
				Material m = station.grid.get(x + ox, y + oy);
				if(m != Material.REFINERY && m != Material.SHIPYARD) continue;
				if(station.grid.count(m) < Station.MACHINE_SIZE)
				{
					say("It takes " + Station.MACHINE_SIZE + " " + m.name().toLowerCase() + " pixels to work.");
				}
				else if(m == Material.REFINERY)
				{
					int n = g.fScreen.ensureField().inventory.refine();
					say(n > 0 ? "Refined " + n + " ore." : "You have no ore to refine.");
					g.fScreen.save();
				}
				else
				{
					setKeys(false, false, false, false);
					g.eScreen.setShipyard(true);
					g.changeScreen("Editor");
				}
				return;
			}
		}
		say("Nothing to use here.");
	}

	/** A mouse click: pick from the bar, or build or remove at the tile under the mouse. */
	public boolean click(int screenX, int screenY, boolean removing)
	{
		Vector3 ui = getCamera().unproject(new Vector3(screenX, screenY, 0));
		if(!station.home && ui.y >= BAR_Y && ui.y < BAR_Y + 44 && ui.x >= BAR_X && ui.x < BAR_X + SLOT * PALETTE.length)
		{
			select((int) ((ui.x - BAR_X) / SLOT));
			return true;
		}
		// the bottom strip belongs to the bar and buttons
		if(ui.y < 120) return false;
		Vector3 at = view.unproject(new Vector3(screenX, screenY, 0));
		int x = (int) Math.floor(at.x / TILE), y = (int) Math.floor(at.y / TILE);
		if(Math.abs(x - tileX()) > BUILD_REACH || Math.abs(y - tileY()) > BUILD_REACH)
		{
			say("Too far away.");
		}
		else if(!removing && x == tileX() && y == tileY())
		{
			say("You're standing there.");
		}
		else if(removing && x == tileX() && y == tileY())
		{
			say("Not while you're standing on it.");
		}
		else
		{
			Inventory inventory = g.fScreen.ensureField().inventory;
			String no = removing ? station.remove(x, y, inventory) : station.place(x, y, PALETTE[selected], inventory);
			if(no != null) say(no);
			else g.fScreen.save();
		}
		return true;
	}

	// the player is a little square, and can only be where all four corners are on floor
	private boolean fits(float x, float y)
	{
		for(int i = 0; i < 4; i++)
		{
			float cx = x + ((i & 1) == 0 ? -HALF : HALF), cy = y + ((i & 2) == 0 ? -HALF : HALF);
			if(!Station.walkable(station.grid.get((int) Math.floor(cx / TILE), (int) Math.floor(cy / TILE)))) return false;
		}
		return true;
	}

	private void walk(float delta)
	{
		float dx = (right ? 1 : 0) - (left ? 1 : 0), dy = (up ? 1 : 0) - (down ? 1 : 0);
		if(dx != 0) facingLeft = dx < 0;
		// one axis at a time, so you slide along walls
		if(fits(px + dx * SPEED * delta, py)) px += dx * SPEED * delta;
		if(fits(px, py + dy * SPEED * delta)) py += dy * SPEED * delta;
	}

	private void follow()
	{
		view.position.set(px, py, 0);
		view.update();
	}

	@Override
	public void render(float delta)
	{
		float step = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
		messageTime -= step;
		walk(step);
		follow();

		ScreenUtils.clear(0, 0, 0, 1);
		g.shape.setProjectionMatrix(view.combined);
		g.shape.begin(ShapeType.Filled);
		int reachX = MainApp.rwidth / TILE / 2 + 2, reachY = MainApp.rheight / TILE / 2 + 2;
		for(int y = tileY() - reachY; y <= tileY() + reachY; y++)
		{
			for(int x = tileX() - reachX; x <= tileX() + reachX; x++)
			{
				InteriorArt.tile(station, x, y, sink);
			}
		}
		InteriorArt.person(px, py, facingLeft, sink);
		g.shape.end();
		drawStatus();
		super.render(delta);
	}

	private void drawStatus()
	{
		BitmapFont font = g.getFont();
		AsteroidField field = g.fScreen.ensureField();
		g.shape.setProjectionMatrix(getCamera().combined);
		if(!station.home)
		{
			g.shape.begin(ShapeType.Filled);
			for(int i = 0; i < PALETTE.length; i++)
			{
				g.shape.setColor(i == selected ? Color.GRAY : Color.DARK_GRAY);
				g.shape.rect(BAR_X + i * SLOT, BAR_Y, SLOT - 6, 44);
				Color.rgba8888ToColor(scratch, PALETTE[i].rgba);
				g.shape.setColor(scratch);
				g.shape.rect(BAR_X + i * SLOT + 8, BAR_Y + 12, 20, 20);
			}
			g.shape.end();
		}
		font.setColor(Color.WHITE);
		font.getData().setScale(0.75f);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		float y = getRHeight() - 12;
		font.draw(g.batch, station.home ? "Home station. WASD walk, E use or leave at the dock."
				: "Your station. WASD walk, E use or leave, left click build, right click remove, 1-6 choose.", 8, y);
		font.draw(g.batch, "Orange: refinery    Blue: shipyard    Yellow stripes: dock", 8, y -= 24);
		y -= 12;
		for(Resource r : Resource.values())
		{
			font.draw(g.batch, r + ": " + field.inventory.stock(r) + "   (ore " + field.inventory.ore(r.ore) + ")", 8, y -= 22);
		}
		if(!station.home)
		{
			for(int i = 0; i < PALETTE.length; i++)
			{
				font.draw(g.batch, (i + 1) + " " + NAMES[i], BAR_X + i * SLOT + 34, BAR_Y + 30);
			}
			int[] cost = Inventory.cost(PALETTE[selected]);
			StringBuilder each = new StringBuilder("Each costs");
			for(Resource r : Resource.values())
			{
				if(cost[r.ordinal()] > 0) each.append(' ').append(cost[r.ordinal()]).append(' ').append(r.name().toLowerCase());
			}
			font.draw(g.batch, each, BAR_X, BAR_Y + 70);
		}
		if(messageTime > 0) font.draw(g.batch, message, getRWidth() / 2 - 150, 150);
		g.batch.end();
		font.getData().setScale(1f);
	}
}
