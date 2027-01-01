package com.mygdx.SimpleUIPack;

import java.util.ArrayList;
import java.util.Arrays;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import com.mygdx.game.MainApp;

/**
 * A grid you paint on. Each cell holds a palette index (0 = empty), and the palette says what color
 * to draw it, so the panel knows nothing about what the indexes mean. Cell (0,0) is the bottom left.
 * There is a second layer of custom colors over the filled cells, for painting how they look.
 * The screen that owns the panel passes the mouse to it.
 */
public class uiDrawPanel extends uiPanel
{
	private static final Color GRID = new Color(1, 1, 1, 0.07f);
	private static final Color MIDDLE = new Color(1, 1, 1, 0.25f);

	private int cols = 64, rows = 64;
	private byte[] cells = new byte[cols * rows];
	private Color[] palette = new Color[] { Color.CLEAR, Color.WHITE };
	private int brush = 1;
	private boolean mirror = false;
	private int[] tints = new int[cols * rows];
	private boolean tinting = false;
	private CellColors colors;

	/** Overrides what color the filled cells are drawn in. */
	public interface CellColors
	{
		int rgba(int x, int y);
	}

	private final Color scratch = new Color();

	public uiDrawPanel(Rectangle r, ArrayList<Object> data)
	{
		super(r, data);
		this.type = ui.DrawPanel;
	}

	public void setGrid(int cols, int rows)
	{
		this.cols = cols;
		this.rows = rows;
		cells = new byte[cols * rows];
		tints = new int[cols * rows];
	}

	/** While tinting, strokes color the filled cells (0 removes the color) instead of filling cells. */
	public void setTinting(boolean t)        { tinting = t; }
	public boolean isTinting()               { return tinting; }
	public void setCellColors(CellColors c)  { colors = c; }

	public int getTint(int x, int y)
	{
		return tints[y * cols + x];
	}

	public void setTint(int x, int y, int rgba)
	{
		if(x >= 0 && y >= 0 && x < cols && y < rows && getCell(x, y) != 0)
		{
			tints[y * cols + x] = rgba;
		}
	}

	public void setPalette(Color[] palette)  { this.palette = palette; }
	public int cols()                        { return cols; }
	public int rows()                        { return rows; }
	public int getBrush()                    { return brush; }
	public void setBrush(int b)              { brush = Math.max(1, Math.min(7, b)); }
	public boolean isMirror()                { return mirror; }
	public void setMirror(boolean m)         { mirror = m; }

	public int getCell(int x, int y)
	{
		return cells[y * cols + x];
	}

	public void setCell(int x, int y, int value)
	{
		if(x >= 0 && y >= 0 && x < cols && y < rows)
		{
			cells[y * cols + x] = (byte) value;
			if(value == 0) tints[y * cols + x] = 0;
		}
	}

	public void clear()
	{
		Arrays.fill(cells, (byte) 0);
		Arrays.fill(tints, 0);
	}

	/** Turns a square drawing a quarter turn clockwise. */
	public void rotate()
	{
		byte[] turnedCells = new byte[cells.length];
		int[] turnedTints = new int[tints.length];
		for(int y = 0; y < rows; y++)
		{
			for(int x = 0; x < cols; x++)
			{
				int to = (cols - 1 - x) * cols + y;
				turnedCells[to] = cells[y * cols + x];
				turnedTints[to] = tints[y * cols + x];
			}
		}
		cells = turnedCells;
		tints = turnedTints;
	}

	/** The column under a screen x position. */
	public int columnAt(float x)  { return (int) Math.floor((x - VRect.x) / (VRect.width / cols)); }
	public int rowAt(float y)     { return (int) Math.floor((y - VRect.y) / (VRect.height / rows)); }

	/** Paints a line of brush stamps, so a fast drag leaves no gaps. */
	public void stroke(int fromX, int fromY, int toX, int toY, int value)
	{
		int steps = Math.max(1, Math.max(Math.abs(toX - fromX), Math.abs(toY - fromY)));
		for(int i = 0; i <= steps; i++)
		{
			stamp(Math.round(fromX + (toX - fromX) * (float) i / steps),
					Math.round(fromY + (toY - fromY) * (float) i / steps), value);
		}
	}

	private void stamp(int x, int y, int value)
	{
		for(int cy = y - brush / 2; cy < y - brush / 2 + brush; cy++)
		{
			for(int cx = x - brush / 2; cx < x - brush / 2 + brush; cx++)
			{
				apply(cx, cy, value);
				if(mirror)
				{
					apply(cx, rows - 1 - cy, value);
				}
			}
		}
	}

	private void apply(int x, int y, int value)
	{
		if(tinting)
		{
			setTint(x, y, value);
		}
		else
		{
			setCell(x, y, value);
		}
	}

	@Override
	public void draw()
	{
		MainApp g = getMainApp();
		float w = VRect.width / cols, h = VRect.height / rows;
		com.badlogic.gdx.Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
		g.shape.setProjectionMatrix(getCamera().combined);
		g.shape.begin(ShapeType.Filled);
		for(int y = 0; y < rows; y++)
		{
			for(int x = 0; x < cols; x++)
			{
				int v = getCell(x, y);
				if(v != 0)
				{
					if(colors == null)
					{
						g.shape.setColor(palette[v]);
					}
					else
					{
						Color.rgba8888ToColor(scratch, colors.rgba(x, y));
						g.shape.setColor(scratch);
					}
					g.shape.rect(VRect.x + x * w, VRect.y + y * h, w, h);
				}
			}
		}
		g.shape.end();

		g.shape.begin(ShapeType.Line);
		g.shape.setColor(GRID);
		for(int x = 1; x < cols; x++)
		{
			g.shape.line(VRect.x + x * w, VRect.y, VRect.x + x * w, VRect.y + VRect.height);
		}
		for(int y = 1; y < rows; y++)
		{
			g.shape.line(VRect.x, VRect.y + y * h, VRect.x + VRect.width, VRect.y + y * h);
		}
		if(mirror)
		{
			g.shape.setColor(MIDDLE);
			g.shape.line(VRect.x, VRect.y + VRect.height / 2, VRect.x + VRect.width, VRect.y + VRect.height / 2);
		}
		g.shape.setColor(uiColor);
		g.shape.rect(VRect.x, VRect.y, VRect.width, VRect.height);
		g.shape.end();
	}

	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		return false;
	}

	@Override
	public void configure(uiBaseDefinition def)
	{
	}
}
