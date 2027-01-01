package com.mygdx.game;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.game.body.AsteroidField;
import com.mygdx.game.body.Material;
import com.mygdx.game.body.PixelBody;
import com.mygdx.game.body.PixelBodyView;
import com.mygdx.game.body.ShipStore;
import com.mygdx.game.body.TestShips;

/** Fly your ship among asteroids, shoot them apart and collect what comes off. One screen is one sector. */
public class ScreenField extends ScreenBase
{
	/** File name, in the save folder, of the design you fly. */
	public static final String ACTIVE_SHIP = "active";
	/** shipSmall.png with its parts marked, flown until you pick your own. */
	public static final String DEFAULT_SHIP = "ships/shipSmall.ship";

	private static final Material[] ORES = { Material.ICE, Material.CARBON, Material.SILICATE, Material.IRON_NICKEL };

	private final MainApp g;
	private final Map<PixelBody, PixelBodyView> views = new IdentityHashMap<PixelBody, PixelBodyView>();
	private final FogOfWar fog = new FogOfWar();
	private boolean foggy = true;
	private final Color scratch = new Color();
	private AsteroidField field;
	private float time;
	private boolean up, down, left, right, firing;

	public ScreenField(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
	}

	public AsteroidField getField() { return field; }
	public void toggleFog()         { foggy = !foggy; }

	public void newField()
	{
		for(PixelBodyView v : views.values()) v.dispose();
		views.clear();
		fog.clear();
		PixelBody ship = null;
		ShipStore store = new ShipStore(g.SaveDir);
		if(store.exists(ACTIVE_SHIP))
		{
			try
			{
				ship = store.load(ACTIVE_SHIP);
			}
			catch(IOException e)
			{
				Gdx.app.error("ScreenField", "Could not load your ship", e);
			}
		}
		field = new AsteroidField(ship != null ? ship : starterShip(), new Random());
	}

	private static PixelBody starterShip()
	{
		try
		{
			String text = Gdx.files.internal(DEFAULT_SHIP).readString("UTF-8");
			return ShipStore.parse(DEFAULT_SHIP, Arrays.asList(text.split("\\r?\\n")));
		}
		catch(Exception e)
		{
			Gdx.app.error("ScreenField", "Could not load " + DEFAULT_SHIP, e);
			return TestShips.fighter();
		}
	}

	public void setKeys(boolean up, boolean down, boolean left, boolean right, boolean firing)
	{
		this.up = up;
		this.down = down;
		this.left = left;
		this.right = right;
		this.firing = firing;
	}

	@Override
	public void render(float delta)
	{
		if(first)
		{
			setKeys(false, false, false, false, false);
			newField();
		}
		float step = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
		time += step;
		field.update(step, (up ? 1 : 0) - (down ? 0.5f : 0), (left ? 1 : 0) - (right ? 1 : 0), firing);

		ScreenUtils.clear(0, 0, 0, 1);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		Backdrop.draw(g.batch);
		g.batch.end();
		drawDust();
		drawBodies();
		drawShotsAndOre();
		if(foggy)
		{
			g.batch.begin();
			fog.draw(g.batch, field.sectorX(), field.sectorY(), field.ship.x, field.ship.y);
			g.batch.end();
		}
		drawStatus();
		super.render(delta);
	}

	// dust streaming into the asteroid that is still forming
	private void drawDust()
	{
		g.shape.setProjectionMatrix(getCamera().combined);
		g.shape.begin(ShapeType.Filled);
		g.shape.setColor(0.55f, 0.45f, 0.38f, 1);
		for(AsteroidField.Rock r : field.rocks)
		{
			if(!r.forming()) continue;
			for(int i = 0; i < 70; i++)
			{
				float fall = (time * 0.12f + i * 0.0613f) % 1f;
				float distance = 70 - fall * 55;
				float angle = i * 2.399f + fall * 1.5f;
				g.shape.rect(r.body.x + (float) Math.cos(angle) * distance, r.body.y + (float) Math.sin(angle) * distance, 1, 1);
			}
		}
		g.shape.end();
	}

	private void drawBodies()
	{
		// drop the images of bodies that broke apart
		for(Iterator<Map.Entry<PixelBody, PixelBodyView>> it = views.entrySet().iterator(); it.hasNext();)
		{
			Map.Entry<PixelBody, PixelBodyView> e = it.next();
			if(e.getKey() != field.ship && !inField(e.getKey()))
			{
				e.getValue().dispose();
				it.remove();
			}
		}
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		for(AsteroidField.Rock r : field.rocks)
		{
			view(r.body).draw(g.batch);
		}
		view(field.ship).draw(g.batch);
		g.batch.end();
	}

	private boolean inField(PixelBody b)
	{
		for(AsteroidField.Rock r : field.rocks)
		{
			if(r.body == b) return true;
		}
		return false;
	}

	private PixelBodyView view(PixelBody b)
	{
		PixelBodyView v = views.get(b);
		if(v == null)
		{
			v = new PixelBodyView(b);
			views.put(b, v);
		}
		return v;
	}

	private void drawShotsAndOre()
	{
		g.shape.setProjectionMatrix(getCamera().combined);
		g.shape.begin(ShapeType.Filled);
		for(AsteroidField.Ore o : field.ore)
		{
			Color.rgba8888ToColor(scratch, o.material.rgba);
			g.shape.setColor(scratch);
			float size = 1 + (float) Math.sqrt(o.amount) * 0.7f;
			g.shape.rect(o.x - size / 2, o.y - size / 2, size, size);
		}
		g.shape.setColor(1f, 0.85f, 0.4f, 1);
		for(AsteroidField.Shot s : field.shots)
		{
			g.shape.rectLine(s.x, s.y, s.x - s.vx * 0.02f, s.y - s.vy * 0.02f, 2);
		}
		g.shape.end();
	}

	private void drawStatus()
	{
		BitmapFont font = g.getFont();
		font.setColor(Color.WHITE);
		font.getData().setScale(0.75f);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		// speed and sector sit where the game screen has them
		font.draw(g.batch, "Speed: " + (int) field.speed() + " px/s", 8, 24);
		font.draw(g.batch, "Sector [" + field.sectorX() + "][" + field.sectorY() + "]", 168, 24);
		float y = getRHeight() - 12;
		font.draw(g.batch, "W/S thrust, A/D turn, Space fire, F fog, R new field, Esc menu", 8, y);
		font.draw(g.batch, "Cargo", 8, y -= 32);
		for(Material m : ORES)
		{
			font.draw(g.batch, m.name().replace('_', '-') + ": " + field.cargo(m), 8, y -= 22);
		}
		font.setColor(Color.RED);
		if(!field.canFly()) font.draw(g.batch, "NO FLIGHT: needs a working reactor and engine", 8, y -= 32);
		if(!field.canShoot()) font.draw(g.batch, "NO WEAPONS: needs a working reactor and weapon", 8, y -= 22);
		font.setColor(Color.WHITE);

		// what is the nearest asteroid?
		AsteroidField.Rock near = null;
		double best = 200;
		for(AsteroidField.Rock r : field.rocks)
		{
			double d = Math.hypot(r.body.x - field.ship.x, r.body.y - field.ship.y);
			if(d < best)
			{
				best = d;
				near = r;
			}
		}
		if(near != null)
		{
			font.draw(g.batch, near.type + "-type asteroid" + (near.forming() ? " (still forming)" : ""), 1650, getRHeight() - 12);
		}
		g.batch.end();
		font.getData().setScale(1f);
	}
}
