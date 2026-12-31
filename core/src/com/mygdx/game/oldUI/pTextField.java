package com.mygdx.game.oldUI;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.mygdx.game.MainApp;

public class pTextField extends PolygonSprite
{
	private static TextureAtlas atlas = new TextureAtlas("ButtonBase.atlas");//0 - default, 1 - hover, 2 - clicked.
	private Array<PolygonRegion> regions = new Array<PolygonRegion>(3);
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static Texture imgBase = new Texture("ButtonBase.png");
	private static TextureRegion tr = new TextureRegion(imgBase);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	private boolean clicked = false, hovering = false, set = false, selected = false;
	private String label = "", initLabel;
	private BitmapFont font;
	private Rectangle VRect;
	private int xPix;
	private Color darkCyan = new Color(0f,0.5f,0.5f,1f);
	
	public pTextField() 
	{
		super(pr);
		initField();
	}
	public pTextField(float x, float y, float w, float h, String s)
	{
		super(pr);
		label = s;
		initLabel = label;
		VRect = new Rectangle(x,y,w,h);
		initField();
	}
	private void initField() 
	{
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		setOrigin(1,1);
		setX(VRect.getX());
		setY(VRect.getY());
		setScale(VRect.getWidth(),VRect.getHeight());
	}
	
	public void draw(MainApp g, OrthographicCamera cam)
	{
		font = g.getFont();
		
		if(label.length()>=8)
		{
			font.getData().setScale(0.65f,0.65f);
			xPix = 6;
		}
		else
		{
			font.getData().setScale(1f,1f);
			xPix = 9;
		}
		
		
		if(!clicked&&!hovering)
		{
			if(!set||label.length()==0)
			{
				label = initLabel;
			}
			setRegion(regions.get(0));
			g.shape.setColor(Color.CYAN);
		}
		else if(!clicked&&hovering)
		{
			if(!set||label.length()==0)
			{
				label = initLabel;
			}
			setRegion(regions.get(1));
			g.shape.setColor(Color.CYAN);
		}
		else if(clicked&&!hovering)
		{
			if(!set)
			{
				label = "";
			}
			setRegion(regions.get(2));
			g.shape.setColor(darkCyan);
		}
		else if(clicked&&hovering)
		{
			if(!set)
			{
				label = "";
			}
			setRegion(regions.get(2));
			g.shape.setColor(darkCyan);
		}
		
		g.shape.setProjectionMatrix(cam.combined);
		g.shape.begin(ShapeType.Line);
			g.shape.set(ShapeRenderer.ShapeType.Line);
			g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
		g.shape.end();
		
		g.batch.begin();
			g.batch.draw(getRegion(),getX(), getY(), getScaleX(), getScaleY());
			if(!set)
			{
				font.setColor(Color.GRAY);
			}
			else
			{
				font.setColor(Color.CYAN);
			}
			font.draw(g.batch,label,(getX()+getWidth()/2)-label.length()*xPix,(getY()+8)+getScaleY()/2);
		g.batch.end();
	}
	
	public void setLabel(String s)
	{
		if(s.length()>0)
		{
			set = true;
			label = s;
		}
		else
		{
			set = false;
			label = initLabel;
		}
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
	public boolean getSelected() 
	{
		return selected;
	}
	public void setSelected(boolean s) 
	{
		selected = s;
	}
	public void dispose()
	{
		atlas.dispose();
		imgBase.dispose();
	}
}
