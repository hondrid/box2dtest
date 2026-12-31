package com.mygdx.game;

import java.io.File;
import java.util.BitSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap.Blending;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.utils.Disposable;

//This is a great example for how we should expand the pixmapHandler minus the fileIO.

public class TextureOverlay extends Texture implements Disposable
{
	private static int w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();
	private final static Pixmap.Format F = Pixmap.Format.RGBA8888;
	private static Pixmap pmh = new Pixmap(w,h,F);
	private final Color c1 = new Color(0,0,0,0.0625f),
			c2 = new Color(0,0,0,0.125f),
			c3 = new Color(0,0,0,0.25f),
			c4 = new Color(0,0,0,0.5f);
	
	private boolean dirty;
	
	public TextureOverlay() 
	{
		super(pmh);
		
		//pmh.setColor(Color.BLACK);
		//pmh.fill();
		
		//dirty = true;
	}
	public void update()
	{
		if(dirty)
		{
			this.draw(pmh, 0, 0);
			dirty = false;
		}
	}
	public void revealArea(float x, float y)
	{
		revealArea((int)x, (int)y);
	}
	public void revealArea(int x, int y)
	{
		
		pmh.setBlending(Blending.None);
		pmh.setColor(c4);
		pmh.fillCircle(x+16, y+16, 128);
		pmh.setColor(c3);
		pmh.fillCircle(x+16, y+16, 120);
		pmh.setColor(c2);
		pmh.fillCircle(x+16, y+16, 64);
		pmh.setColor(c1);
		pmh.fillCircle(x+16, y+16, 32);
		
		dirty = true;
	}
	public void draw(PolygonSpriteBatch b)
	{
		update();
		b.draw(this,0,0);
	}
	
	public void newOverlay() 
	{
		pmh.setColor(Color.BLACK);
		pmh.fill();
		dirty = true;
	}
	public Pixmap getPixmapHandle()
	{
		return pmh;
	}
	public void loadFromPng(Pixmap p) 
	{
		pmh.drawPixmap(p,0,0);
		dirty = true;
	}
	public void savePMHToPNG(File f)
	{
		FileHandle fh = new FileHandle(f+"\\overlay.png");
		PixmapIO.writeCIM(fh, pmh);
	}

	public void Dispose()
	{
		this.dispose();
	}


}
