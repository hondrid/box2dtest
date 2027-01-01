package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;

/** The shared background image. Draws nothing if assets/lolwtf.png is missing. */
final class Backdrop
{
	private static Texture image;
	private static boolean loaded;

	static void draw(PolygonSpriteBatch batch)
	{
		if(!loaded)
		{
			loaded = true;
			FileHandle file = Gdx.files.internal("lolwtf.png");
			if(file.exists())
			{
				image = new Texture(file);
			}
		}
		if(image!=null)
		{
			batch.draw(image, 0, 0, 8640, 6480);
		}
	}
}
