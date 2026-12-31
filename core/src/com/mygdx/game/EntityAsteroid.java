package com.mygdx.game;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class EntityAsteroid extends EntityVectorBase
{
	private TextureAtlas atlas = new TextureAtlas("Asteroids.atlas");
	private Array<PolygonRegion> regions = new Array<PolygonRegion>(4);
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static Random rand = new Random();
	private int xr = rand.nextInt(1856)+32;
	private int yr = rand.nextInt(1016)+32;
	private int rot = rand.nextInt(360);
	private byte type;
	public EntityAsteroid(int sx, int sy)
	{
		super(sx,sy);
		setSector(sx,sy);
		setTypeId(1);
		type = (byte)rand.nextInt(4);
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		setSize(32,32);
		if((xr>900 && xr<1000)&&(yr>500&&yr<600))
		{
			xr = rand.nextInt(1856)+32;
			yr = rand.nextInt(1016)+32;
		}
		setPos(xr,yr);
		setOrigin(16,16);
		setHeading(rot);
		setHPMax(10);
		setMass(10);
		calcHitVert(regionToTexture(regions.get(type).getRegion()));
		hitbox.setVertices(getHitVert());
		hitbox.setOrigin(16,16);
		updateHitpos();
		setRegion(regions.get(type));
	}
	public Texture regionToTexture(TextureRegion region) 
	{
	    TextureData textureData = region.getTexture().getTextureData();
	    if (!textureData.isPrepared()) 
	    {
	        textureData.prepare();
	    }
	    Pixmap pixmap = textureData.consumePixmap();
	    Pixmap regionPixmap = new Pixmap(region.getRegionWidth(), region.getRegionHeight(), pixmap.getFormat());
	    regionPixmap.drawPixmap(pixmap, 0, 0, region.getRegionX(), region.getRegionY(), region.getRegionWidth(), region.getRegionHeight());
	    Texture newTexture = new Texture(regionPixmap);
	    pixmap.dispose();
	    regionPixmap.dispose();
	    return newTexture;
	}
	@Override
	public void dispose()
	{
		atlas.dispose();
		super.dispose();
	}
}
