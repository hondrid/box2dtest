package com.mygdx.game.oldUI;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.mygdx.game.MainApp;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;


public class baseButton extends PolygonSprite
{
	private static TextureAtlas atlas = new TextureAtlas("ButtonBase.atlas");//0 - default, 1 - hover, 2 - clicked.
	public Array<PolygonRegion> regions = new Array<PolygonRegion>(3);
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static Texture imgBase = new Texture("ButtonBase.png");
	private static TextureRegion tr = new TextureRegion(imgBase);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	private boolean clicked = false, hovering = false;
	public String label = "";
	public BitmapFont font;
	public Rectangle VRect;
	public baseButton() 
	{
		super(pr);
		initButton();
	}
	
	public baseButton(float x, float y, float w, float h, String s) 
	{
		super(pr);
		label = s;
		VRect = new Rectangle(x,y,w,h);
		initButton();
	}
	private void initButton() 
	{
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		setOrigin(1,1);
		setX(VRect.getX());
		setY(VRect.getY());
	}
	public void draw(MainApp g, OrthographicCamera cam)
	{
		font = g.getFont();
		if(!clicked&&!hovering)
		{
			this.setRegion(regions.get(0));
		}
		else if(!clicked&&hovering)
		{
			this.setRegion(regions.get(1));
		}
		else if(clicked&&!hovering)
		{
			this.setRegion(regions.get(2));
		}
		else if(clicked&&hovering)
		{
			this.setRegion(regions.get(2));
		}
		
		g.batch.begin();
			g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
			font.setColor(Color.CYAN);
			font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-label.length()*6,(VRect.getY()+VRect.getHeight()/2)+10);
		g.batch.end();
	}
	public void setLabel(String s)
	{
		label = s;
	}
	
	public String getLabel()
	{
		return label;
	}
	
	public Rectangle getBounds()
	{
		return VRect;
	}
	
	public void setHovering(boolean b)
	{
		hovering = b;
	}
	
	public void setClicked(boolean b)
	{
		clicked = b;
	}
	public boolean getClicked()
	{
		return clicked;
	}
	public void dispose()
	{
		atlas.dispose();
		imgBase.dispose();
	}
}