package com.mygdx.game;

import java.util.Random;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class EntityGrowingAsteroid extends EntityVectorBase
{
	private static Random rand = new Random();
	private int xr = rand.nextInt(1856)+32;
	private int yr = rand.nextInt(1016)+32;
	
	private static TexturePixmapHandler img = new TexturePixmapHandler();
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr, vert, tris);
	
	
	public EntityGrowingAsteroid(int sx, int sy)
	{
		super(sx,sy);
		setHPMax(10);
		setPos(1920/2+128,1080/2+128);
		setTypeId(2);
		init();
		setRegion(pr);
	}
	public void init()
	{
		img.newPixmap(getPosArr()[0],getPosArr()[1],32,32);
		img.fillRect(new Rectangle(8,8,16,16));
		img.updatePM();
	}
	
	public void drawPM(PolygonSpriteBatch b)
	{
		img.draw(b,getPos().x,getPos().y,getRotation());
	}
}
