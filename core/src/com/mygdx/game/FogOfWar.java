package com.mygdx.game;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * The same darkness as TextureOverlay, with the same rings around the ship, kept for each sector
 * visited. It is stored at half size to save memory.
 */
public class FogOfWar
{
	private static final int W = 960, H = 540;
	private static final Color[] RINGS = { new Color(0, 0, 0, 0.5f), new Color(0, 0, 0, 0.25f),
			new Color(0, 0, 0, 0.125f), new Color(0, 0, 0, 0.0625f) };
	private static final int[] RADII = { 64, 60, 32, 16 };

	private final Map<String, Pixmap> sectors = new HashMap<String, Pixmap>();
	private final Texture texture = new Texture(W, H, Pixmap.Format.RGBA8888);

	public void draw(Batch batch, int sectorX, int sectorY, float shipX, float shipY)
	{
		String key = sectorX + "," + sectorY;
		Pixmap p = sectors.get(key);
		if(p == null)
		{
			p = new Pixmap(W, H, Pixmap.Format.RGBA8888);
			p.setBlending(Pixmap.Blending.None);
			p.setColor(Color.BLACK);
			p.fill();
			sectors.put(key, p);
		}
		// Pixmap rows count from the top
		int x = (int) (shipX / 2), y = H - (int) (shipY / 2);
		for(int i = 0; i < RINGS.length; i++)
		{
			p.setColor(RINGS[i]);
			p.fillCircle(x, y, RADII[i]);
		}
		texture.draw(p, 0, 0);
		batch.draw(texture, 0, 0, W * 2, H * 2);
	}

	public void clear()
	{
		for(Pixmap p : sectors.values()) p.dispose();
		sectors.clear();
	}
}
