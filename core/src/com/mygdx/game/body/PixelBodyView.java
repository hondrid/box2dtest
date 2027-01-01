package com.mygdx.game.body;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

/** Draws one PixelBody. Each view owns its image, so damage to one body never shows on another. */
public class PixelBodyView implements Disposable
{
	private final PixelBody body;
	private final Pixmap pixmap;
	private final Texture texture;
	private int drawn = -1;

	public PixelBodyView(PixelBody body)
	{
		this.body = body;
		pixmap = new Pixmap(body.width, body.height, Pixmap.Format.RGBA8888);
		pixmap.setBlending(Pixmap.Blending.None);
		texture = new Texture(pixmap);
	}

	public void draw(Batch batch)
	{
		if(drawn != body.version())
		{
			for(int y = 0; y < body.height; y++)
			{
				for(int x = 0; x < body.width; x++)
				{
					// Pixmap rows count from the top
					pixmap.drawPixel(x, body.height - 1 - y, ShipSkin.color(body, x, y));
				}
			}
			texture.draw(pixmap, 0, 0);
			drawn = body.version();
		}
		float ox = body.centerX() * PixelBody.CELL, oy = body.centerY() * PixelBody.CELL;
		batch.draw(texture, body.x - ox, body.y - oy, ox, oy,
				body.width * PixelBody.CELL, body.height * PixelBody.CELL, 1, 1,
				body.angle * MathUtils.radiansToDegrees, 0, 0, body.width, body.height, false, false);
	}

	@Override
	public void dispose()
	{
		texture.dispose();
		pixmap.dispose();
	}
}
