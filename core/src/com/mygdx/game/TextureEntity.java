package com.mygdx.game;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Pixmap.Blending;

public class TextureEntity extends Texture implements Disposable
{
	private boolean dirty;
	private final static Pixmap.Format F = Pixmap.Format.RGBA8888;
	private static int width = 32, height = 32;
	private float x, y, zoom = 1, invzoom = 1, rotation = 0;
	private int tX = 0, tY = 0;
	
	private static Pixmap pm = new Pixmap(width,height,F);

	private Color alpha = new Color(0,0,0,0);
	public TextureEntity()
	{
		super(pm);
	}
	public TextureEntity(FileHandle file)
	{
		this();
		pm = new Pixmap(file);
		dirty = true;
		update();
	}
	
	public TextureEntity(String s)
	{
		this();
		// internal also finds the assets on the classpath, so the working directory does not matter
		pm = new Pixmap(com.badlogic.gdx.Gdx.files.internal(s));
		dirty = true;
		update();
	}
	
	public void update()
	{
		if(dirty)
		{
			this.draw(pm, 0, 0);
			dirty = false;
		}
	}
	
	public void drawPixel(float x, float y, Color c)
	{
		drawPixel((int)x,(int)y,c);
	}
	
	public void drawPixel(int px, int py, Color c)
	{
		pm.setBlending(Blending.None);
		pm.setColor(c);
		pm.drawPixel(px, py);
		dirty = true;
	}
	
	public void explode(int x, int y, int r)
	{
		pm.setBlending(Blending.None);
		pm.setColor(alpha);
		pm.fillCircle(x+this.getWidth()/2, y+this.getHeight()/2, r);
		
		dirty = true;
	}
	
	public void draw(PolygonSpriteBatch b)
	{
		update();
		b.draw(	this, x+(zoom-1)*width/2, y+(zoom-1)*height/2,
				width/2, height/2,
				width*invzoom, height*invzoom,
				zoom, zoom, rotation,
				tX, tY, 
				(int) (pm.getWidth()*invzoom), (int) (pm.getHeight()*invzoom),
				false,false );
	}
	
	@Override
	public void dispose() 
	{
		// TODO Auto-generated method stub
		
	}
}
