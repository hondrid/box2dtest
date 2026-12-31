package com.mygdx.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class EntityPlayerShip extends EntityVectorBase
{
	
	/*
	 * Implement player data storage.
	 * 
	 */
	
	private static Texture img = new Texture("shipSmall.png");
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	
	float[] xp = new float[9];
	float[] levels = new float[9];
	public EntityPlayerShip() 
	{
		super(new PolygonRegion(new TextureRegion(img),vert,tris));
		setTextureFile("shipSmall.png");
		setSector(500,500);
		setTypeId(0);
		setSize(32,32);
		setPos(960,540);
		setHPMax(100);
		setOrigin(16,16);
		setMass(2);
		this.calcHitVert(img);
		hitbox.setVertices(getHitVert());
		hitbox.setOrigin(16,16);
		
	}
	public void load(String[] shipData)
	{
		setTextureFile(shipData[4]);
		setRegion(new PolygonRegion(new TextureRegion(getEntityTexture()),vert,tris));
		setSector(Integer.parseInt(shipData[0]),Integer.parseInt(shipData[1]));
		setPos(Integer.parseInt(shipData[2]),Integer.parseInt(shipData[3]));
	}
	public void dispose()
	{
		img.dispose();
		super.dispose();
	}

}
