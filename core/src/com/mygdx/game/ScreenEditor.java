package com.mygdx.game;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.uiButton;
import com.mygdx.SimpleUIPack.uiDrawPanel;
import com.mygdx.SimpleUIPack.uiScrollPanel;
import com.mygdx.SimpleUIPack.uiTextField;
import com.mygdx.game.body.Inventory;
import com.mygdx.game.body.Material;
import com.mygdx.game.body.Resource;
import com.mygdx.game.body.AsteroidField;
import com.mygdx.game.body.PixelBody;
import com.mygdx.game.body.ShipSkin;
import com.mygdx.game.body.ShipStore;

/** Draw a ship pixel by pixel. Left button paints, right button erases. */
public class ScreenEditor extends ScreenBase
{
	private static final int GRID = 64;
	private static final int FIRST_ITEM = 3; // the scroll panel's up, down and slider come first

	// the order of the material buttons in editor.json, top to bottom
	private static final Material[] BUTTONS = { Material.HULL, Material.REACTOR, Material.ENGINE,
			Material.WEAPON, Material.LIFE_SUPPORT, Material.EMPTY };

	// paint colors, mostly picked from shipSmall.png; the first puts a pixel back to automatic
	private static final int[] PAINTS = { 0, 0x1d1d1dff, 0x393939ff, 0x525254ff,
			0x686868ff, 0x8a8a8eff, 0xc8c8ccff, 0x0e1450ff,
			0x70709cff, 0x6797ccff, 0x62e5f7ff, 0x8ac0dcff,
			0xb03a34ff, 0xe08a2cff, 0xe8d24aff, 0x4a9a60ff };
	private static final int SWATCH = 56, GAP = 8, PAINT_X = 280, PAINT_TOP = 408;

	private int paint = PAINTS[4];

	private final MainApp g;
	private final ShipStore store;
	private uiDrawPanel canvas;
	private uiTextField nameField;
	private uiScrollPanel shipList;
	private Material brushMaterial = Material.HULL;
	private String status = "";
	private boolean listStale = true, lookStale = true;
	private boolean shipyard; // opened from a station, where ships can be built

	public ScreenEditor(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
		store = new ShipStore(new File(g.SaveDir, "Ships"));
		try
		{
			// so the original ship can be loaded and changed
			store.addIfMissing("shipSmall", Gdx.files.internal(ScreenField.DEFAULT_SHIP).readString("UTF-8"));
		}
		catch(IOException e)
		{
			Gdx.app.error("ScreenEditor", "Could not copy the starter ship", e);
		}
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
	// picking a part goes back to editing parts
	public void setBrushMaterial(Material m) { brushMaterial = m; setPainting(false); }
	public int getPaint()                    { return paint; }

	/** What the brush puts down on the layer being edited. */
	public int brushValue()
	{
		return canvas.isTinting() ? paint : brushMaterial.ordinal();
	}

	public void setPainting(boolean on)
	{
		canvas.setTinting(on);
		canvas.setCellColors(on ? new uiDrawPanel.CellColors()
		{
			private PixelBody look;

			@Override
			public int rgba(int x, int y)
			{
				// rebuilt once a frame, on the first cell drawn
				if(look == null || lookStale)
				{
					look = canvasBody();
					lookStale = false;
				}
				return ShipSkin.color(look, x, y);
			}
		} : null);
	}

	/** Picks a paint color if the point is on the palette. */
	public boolean pickPaint(float x, float y)
	{
		if(!canvas.isTinting()) return false;
		for(int i = 0; i < PAINTS.length; i++)
		{
			float sx = swatchX(i), sy = swatchY(i);
			if(x >= sx && x < sx + SWATCH && y >= sy && y < sy + SWATCH)
			{
				paint = PAINTS[i];
				return true;
			}
		}
		return false;
	}

	private static float swatchX(int i) { return PAINT_X + (i % 4) * (SWATCH + GAP); }
	private static float swatchY(int i) { return PAINT_TOP - SWATCH - (i / 4) * (SWATCH + GAP); }

	// the whole canvas as a body, untrimmed, so cells line up
	private PixelBody canvasBody()
	{
		PixelBody body = new PixelBody(GRID, GRID);
		for(int y = 0; y < GRID; y++)
		{
			for(int x = 0; x < GRID; x++)
			{
				body.set(x, y, Material.values()[canvas.getCell(x, y)]);
				body.setPaint(x, y, canvas.getTint(x, y));
			}
		}
		return body;
	}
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
				body.setPaint(x - minX, y - minY, canvas.getTint(x, y));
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
					canvas.setTint(left + x, bottom + y, ship.getPaint(x, y));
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

	public void setShipyard(boolean b) { shipyard = b; status = ""; }

	/** Builds the drawing as your ship. The old ship is traded in at full value. */
	public void fly()
	{
		PixelBody ship = design();
		if(!shipyard)
		{
			status = "Build ships at a station's shipyard.";
		}
		else if(ship == null)
		{
			status = "Draw something first.";
		}
		else if(ship.pieceCount() > 1 || ship.workingParts(Material.REACTOR) == 0 || ship.workingParts(Material.ENGINE) == 0)
		{
			status = "A ship needs to be one piece, with a working reactor and engine.";
		}
		else
		{
			AsteroidField field = g.fScreen.ensureField();
			PixelBody old = field.ship;
			if(!field.inventory.trade(Inventory.cost(ship), Inventory.cost(old)))
			{
				status = "Not enough refined material.";
				return;
			}
			try
			{
				new ShipStore(g.SaveDir).save(ScreenField.ACTIVE_SHIP, ship);
				field.setShip(ship);
				g.fScreen.save();
				status = "Built! Undock to fly it.";
			}
			catch(IOException e)
			{
				field.inventory.trade(Inventory.cost(old), Inventory.cost(ship));
				status = "Could not save: " + e.getMessage();
			}
		}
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
		lookStale = true;
		ScreenUtils.clear(0, 0, 0, 1);
		super.render(delta);
		drawSwatches();
		drawSizeGuide();
		drawText();
	}

	// the middle 32 by 32 cells: the size of shipSmall.png and the asteroid art
	private void drawSizeGuide()
	{
		com.badlogic.gdx.math.Rectangle r = canvas.getVRect();
		g.shape.setProjectionMatrix(getCamera().combined);
		g.shape.begin(ShapeType.Line);
		g.shape.setColor(0.35f, 0.6f, 0.75f, 1);
		g.shape.rect(r.x + r.width / 4, r.y + r.height / 4, r.width / 2, r.height / 2);
		g.shape.end();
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
		if(canvas.isTinting())
		{
			for(int i = 0; i < PAINTS.length; i++)
			{
				float x = swatchX(i), y = swatchY(i);
				if(PAINTS[i] == paint)
				{
					g.shape.setColor(Color.WHITE);
					g.shape.rect(x - 4, y - 4, SWATCH + 8, SWATCH + 8);
				}
				g.shape.setColor(PAINTS[i] == 0 ? Color.BLACK : new Color(PAINTS[i]));
				g.shape.rect(x, y, SWATCH, SWATCH);
			}
			// an X marks the automatic swatch
			g.shape.setColor(Color.GRAY);
			g.shape.rectLine(swatchX(0) + 8, swatchY(0) + 8, swatchX(0) + SWATCH - 8, swatchY(0) + SWATCH - 8, 3);
			g.shape.rectLine(swatchX(0) + 8, swatchY(0) + SWATCH - 8, swatchX(0) + SWATCH - 8, swatchY(0) + 8, 3);
		}
		g.shape.end();
	}

	private void drawText()
	{
		BitmapFont font = g.getFont();
		font.setColor(Color.WHITE);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
		font.draw(g.batch, canvas.isTinting() ? "Editing looks. Left click colors, right click goes back to automatic."
				: "Editing parts. Left click places, right click erases.", 576, 1000);
		font.draw(g.batch, "Brush size " + canvas.getBrush() + "   Mirror " + (canvas.isMirror() ? "on" : "off"), 280, 590);
		font.draw(g.batch, status, 576, 150);
		font.draw(g.batch, "FRONT >>", 1250, 975);
		font.draw(g.batch, "Blue box: 32 x 32, the size of shipSmall", 576, 120);

		// what it costs to build, and whether its parts would work
		PixelBody ship = design();
		float y = 420;
		if(ship != null)
		{
			font.draw(g.batch, "Pixels", 1400, y);
			for(Material m : Material.values())
			{
				if(m == Material.EMPTY || ship.count(m) == 0) continue;
				boolean broken = m.minPart > 0 && ship.workingParts(m) == 0;
				font.setColor(broken ? Color.RED : Color.WHITE);
				font.draw(g.batch, m.name().replace('_', ' ') + ": " + ship.count(m)
						+ (broken ? "  (needs " + m.minPart + " touching)" : ""), 1400, y -= 24);
			}
			font.setColor(Color.WHITE);
			if(shipyard)
			{
				AsteroidField field = g.fScreen.ensureField();
				int[] price = Inventory.cost(ship), back = Inventory.cost(field.ship);
				font.draw(g.batch, "To build (after trade-in), you have", 1400, y -= 36);
				for(Resource r : Resource.values())
				{
					int due = price[r.ordinal()] - back[r.ordinal()];
					font.setColor(due > field.inventory.stock(r) ? Color.RED : Color.WHITE);
					font.draw(g.batch, r + ": " + due + " / " + field.inventory.stock(r), 1400, y -= 24);
				}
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
