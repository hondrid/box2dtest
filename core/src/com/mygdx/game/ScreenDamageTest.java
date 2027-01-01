package com.mygdx.game;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.game.body.Material;
import com.mygdx.game.body.PixelBody;
import com.mygdx.game.body.PixelBodyView;
import com.mygdx.game.body.TestShips;

/** Click to blast pixels off a ship and watch the loose pieces drift away. R resets. */
public class ScreenDamageTest extends ScreenBase
{
	private static final float BLAST_RADIUS = 3f; // cells
	private static final float MAGNIFY = 7f;

	private final com.badlogic.gdx.graphics.OrthographicCamera view =
			new com.badlogic.gdx.graphics.OrthographicCamera(MainApp.rwidth, MainApp.rheight);

	private final MainApp g;
	private final ArrayList<PixelBody> bodies = new ArrayList<PixelBody>();
	private final ArrayList<PixelBodyView> views = new ArrayList<PixelBodyView>();
	private PixelBody ship;
	private PixelBody design; // null means the built in test ship

	public ScreenDamageTest(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
		view.zoom = 1f / MAGNIFY; // centered on 0,0, where the ship is placed
		view.update();
	}

	public void setDesign(PixelBody design)
	{
		this.design = design;
		first = true;
	}

	public void resetShip()
	{
		for(PixelBodyView v : views) v.dispose();
		views.clear();
		bodies.clear();
		ship = design == null ? TestShips.fighter() : design.copy();
		ship.place(0, 0);
		add(ship);
	}

	private void add(PixelBody b)
	{
		bodies.add(b);
		views.add(new PixelBodyView(b));
	}

	public void fire(float x, float y)
	{
		for(int i = bodies.size() - 1; i >= 0; i--)
		{
			PixelBody b = bodies.get(i);
			if(b.erase(x, y, BLAST_RADIUS) == 0)
			{
				continue;
			}
			List<PixelBody> pieces = b.split();
			if(pieces.size() == 1 && pieces.get(0) == b)
			{
				continue;
			}
			bodies.remove(i);
			views.remove(i).dispose();

			// the piece with the most reactor is still the ship; the rest gets thrown clear
			PixelBody core = null;
			if(b == ship)
			{
				for(PixelBody p : pieces)
				{
					if(core == null || score(p) > score(core)) core = p;
				}
				ship = core;
			}
			for(PixelBody p : pieces)
			{
				if(p != core)
				{
					float dx = p.x - x, dy = p.y - y;
					float length = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
					p.vx += dx / length * 6f;
					p.vy += dy / length * 6f;
					p.spin += MathUtils.random(-0.6f, 0.6f);
				}
				add(p);
			}
		}
	}

	private static int score(PixelBody p)
	{
		return p.count(Material.REACTOR) * 10000 + p.size();
	}

	public com.badlogic.gdx.graphics.OrthographicCamera getView() { return view; }
	public PixelBody getShip()            { return ship; }
	public List<PixelBody> getBodies()    { return bodies; }

	@Override
	public void render(float delta)
	{
		if(first)
		{
			resetShip();
		}
		ScreenUtils.clear(0, 0, 0, 1);
		g.batch.setProjectionMatrix(view.combined);
		g.batch.begin();
		for(int i = 0; i < bodies.size(); i++)
		{
			bodies.get(i).update(Math.min(Gdx.graphics.getDeltaTime(), 0.05f));
			views.get(i).draw(g.batch);
		}
		g.batch.end();
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		drawStatus();
		g.batch.end();
		super.render(delta);
	}

	private void drawStatus()
	{
		BitmapFont font = g.getFont();
		font.setColor(Color.WHITE);
		float y = getRHeight() - 30;
		font.draw(g.batch, "Click to fire. R resets.", 30, y);
		font.draw(g.batch, "Pieces: " + bodies.size(), 30, y -= 30);
		if(ship == null)
		{
			return;
		}
		for(Material m : new Material[] { Material.REACTOR, Material.ENGINE, Material.WEAPON, Material.LIFE_SUPPORT })
		{
			int working = ship.workingParts(m);
			font.setColor(working > 0 ? Color.WHITE : Color.RED);
			font.draw(g.batch, m.name().replace('_', ' ') + ": " + (working > 0 ? working + " working" : "OFFLINE"), 30, y -= 30);
		}
		font.setColor(Color.WHITE);
	}
}
