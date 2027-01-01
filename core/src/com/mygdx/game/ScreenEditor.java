package com.mygdx.game;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.uiButton;
import com.mygdx.SimpleUIPack.uiDrawPanel;
import com.mygdx.SimpleUIPack.uiScrollPanel;
import com.mygdx.SimpleUIPack.uiTextField;
import com.mygdx.game.body.Material;
import com.mygdx.game.body.PixelBody;
import com.mygdx.game.body.ShipStore;

/** Draw a ship pixel by pixel. Left button paints, right button erases. */
public class ScreenEditor extends ScreenBase
{
	private static final int GRID = 64;
	private static final int FIRST_ITEM = 3; // the scroll panel's up, down and slider come first

	// the order of the material buttons in editor.json, top to bottom
	private static final Material[] BUTTONS = { Material.HULL, Material.REACTOR, Material.ENGINE,
			Material.WEAPON, Material.LIFE_SUPPORT, Material.EMPTY };

	private final MainApp g;
	private final ShipStore store;
	private uiDrawPanel canvas;
	private uiTextField nameField;
	private uiScrollPanel shipList;
	private Material brushMaterial = Material.HULL;
	private String status = "";
	private boolean listStale = true;

	public ScreenEditor(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
		store = new ShipStore(new File(g.SaveDir, "Ships"));
	}

	@Override
	protected void onBuilt()
	{
		canvas = find("canvas");
		nameField = find("shipName");
		shipList = find("ships");
		canvas.setGrid(GRID, GRID);
		Color[] palette = new Color[Material.values().length];
		for(Material m : Material.values())
		{
			palette[m.ordinal()] = new Color(m.rgba);
		}
		canvas.setPalette(palette);
		canvas.setMirror(true);
	}

	public uiDrawPanel getCanvas()       { return canvas; }
	public Material getBrushMaterial()   { return brushMaterial; }
	public void setBrushMaterial(Material m) { brushMaterial = m; }
	public String getStatus()            { return status; }
	public ShipStore getStore()          { return store; }

	/** The drawing as a body, trimmed to the pixels used. Null when the canvas is empty. */
	public PixelBody design()
	{
		int minX = GRID, minY = GRID, maxX = -1, maxY = -1;
		for(int y = 0; y < GRID; y++)
		{
			for(int x = 0; x < GRID; x++)
			{
				if(canvas.getCell(x, y) != 0)
				{
					minX = Math.min(minX, x);
					maxX = Math.max(maxX, x);
					minY = Math.min(minY, y);
					maxY = Math.max(maxY, y);
				}
			}
		}
		if(maxX < 0)
		{
			return null;
		}
		PixelBody body = new PixelBody(maxX - minX + 1, maxY - minY + 1);
		for(int y = minY; y <= maxY; y++)
		{
			for(int x = minX; x <= maxX; x++)
			{
				body.set(x - minX, y - minY, Material.values()[canvas.getCell(x, y)]);
			}
		}
		body.recenter();
		return body;
	}

	public void save()
	{
		String name = nameField.isSet() ? ShipStore.cleanName(nameField.getLabel()) : "";
		PixelBody ship = design();
		if(name.length() == 0)
		{
			status = "Type a ship name first.";
		}
		else if(ship == null)
		{
			status = "Draw something first.";
		}
		else
		{
			try
			{
				boolean replaced = store.exists(name);
				store.save(name, ship);
				status = (replaced ? "Saved over " : "Saved ") + name;
				listStale = true;
			}
			catch(IOException e)
			{
				status = "Could not save: " + e.getMessage();
			}
		}
	}

	public void loadSelected()
	{
		int i = shipList.getSelected() - FIRST_ITEM;
		List<String> names = store.list();
		if(i < 0 || i >= names.size())
		{
			status = "Pick a ship in the list first.";
			return;
		}
		try
		{
			PixelBody ship = store.load(names.get(i));
			if(ship.width > GRID || ship.height > GRID)
			{
				status = names.get(i) + " is too big for this editor.";
				return;
			}
			canvas.clear();
			int left = (GRID - ship.width) / 2, bottom = (GRID - ship.height) / 2;
			for(int y = 0; y < ship.height; y++)
			{
				for(int x = 0; x < ship.width; x++)
				{
					canvas.setCell(left + x, bottom + y, ship.get(x, y).ordinal());
				}
			}
			nameField.setLabel(names.get(i));
			status = "Loaded " + names.get(i);
		}
		catch(IOException e)
		{
			status = "Could not load: " + e.getMessage();
		}
	}

	public void test()
	{
		PixelBody ship = design();
		if(ship == null)
		{
			status = "Draw something first.";
			return;
		}
		g.dScreen.setDesign(ship);
		g.changeScreen("DamageTest");
	}

	private void refreshList()
	{
		shipList.clear();
		for(String s : store.list())
		{
			shipList.add(new uiButton(0, 0, shipList.getVRect().width - 8, 32, s, true, shipList.getAppData()));
		}
		listStale = false;
	}

	@Override
	public void render(float delta)
	{
		if(listStale)
		{
			refreshList();
		}
		ScreenUtils.clear(0, 0, 0, 1);
		super.render(delta);
		drawSwatches();
		drawText();
	}

	private void drawSwatches()
	{
		g.shape.setProjectionMatrix(getCamera().combined);
		g.shape.begin(ShapeType.Filled);
		for(int i = 0; i < BUTTONS.length; i++)
		{
			float y = 900 - i * 48;
			if(BUTTONS[i] == brushMaterial)
			{
				g.shape.setColor(Color.WHITE);
				g.shape.rect(276, y - 4, 40, 40);
			}
			g.shape.setColor(BUTTONS[i] == Material.EMPTY ? Color.DARK_GRAY : new Color(BUTTONS[i].rgba));
			g.shape.rect(280, y, 32, 32);
		}
		g.shape.end();
	}

	private void drawText()
	{
		BitmapFont font = g.getFont();
		font.setColor(Color.WHITE);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		font.draw(g.batch, "Left click paints, right click erases.", 576, 1000);
		font.draw(g.batch, "Brush size " + canvas.getBrush() + "   Mirror " + (canvas.isMirror() ? "on" : "off"), 280, 590);
		font.draw(g.batch, status, 576, 150);

		// what it costs to build, and whether its parts would work
		PixelBody ship = design();
		float y = 420;
		if(ship != null)
		{
			font.draw(g.batch, "Pixels needed", 1400, y);
			for(Material m : Material.values())
			{
				if(m == Material.EMPTY || ship.count(m) == 0) continue;
				boolean broken = m.minPart > 0 && ship.workingParts(m) == 0;
				font.setColor(broken ? Color.RED : Color.WHITE);
				font.draw(g.batch, m.name().replace('_', ' ') + ": " + ship.count(m)
						+ (broken ? "  (needs " + m.minPart + " touching)" : ""), 1400, y -= 28);
			}
			int pieces = ship.pieceCount();
			if(pieces > 1)
			{
				font.setColor(Color.RED);
				font.draw(g.batch, "Warning: " + pieces + " separate pieces", 1400, y -= 28);
			}
		}
		font.setColor(Color.WHITE);
		g.batch.end();
	}
}
