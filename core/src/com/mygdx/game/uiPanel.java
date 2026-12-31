package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

public class uiPanel extends uiBase
{
	private int locX, locY;
	public boolean bordered = false, prime = false, focusable = true;
	public BitmapFont font;
	
	public uiPanel() 
	{
		super();
		this.type = 0;
	}
	public uiPanel(float x, float y, float w, float h)
	{
		super(x,y,w,h);
		this.type = 0;
	}
	
	public uiPanel(float x, float y, float w, float h, boolean f)
	{
		super(x,y,w,h);
		this.type = 0;
		focusable = f;
	}
	
	public void draw(MainApp g, OrthographicCamera cam)
	{
		if(focusable)
		{
			super.draw(g, cam);
			g.shape.setProjectionMatrix(cam.combined);
			borderedCheck(g);
		}
		else
		{
			g.shape.setProjectionMatrix(cam.combined);
			borderedCheck(g);
		}
	}
	
	public void borderedCheck(MainApp g)
	{
		if(bordered)
		{
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.setColor(uiColor);
				g.shape.rect(VRect.getX()-VRect.getWidth()/2,VRect.getY()-VRect.getHeight()/2,VRect.getWidth(),VRect.getHeight());
			g.shape.end();
		}
	}
	
	public void addButton(float x , float y)
	{
		subs.add(new uiButton(VRect.getX()+x, VRect.getY()+y,VRect.getWidth()-6,24,bordered));
	}
	
	public void addButton(float x , float y, boolean b)
	{
		subs.add(new uiButton(VRect.getX()+x, VRect.getY()+y,VRect.getWidth()-6,24,b));
	}
	
	public void addButton(float x, float y, String l, boolean b)
	{
		subs.add(new uiButton(VRect.getX()+x, VRect.getY()+y,VRect.getWidth()-6,24,l,b));
	}
	
	public void addButton(float x, float y, float w, float h, String l, boolean b)
	{
		subs.add(new uiButton(VRect.getX()+x, VRect.getY()+y,w,h,l,b));
	}
	
	public void setHovering(boolean b)
	{
		hovering = b;
		if(focusable)
		{
			if(hovering)
			{
				setRegion(regions.get(1));
			}
			else
			{
				setRegion(regions.get(0));
			}
		}
		else
		{
			setRegion(regions.get(0));
		}
	}
	
	public void setClicked(boolean b, int x, int y)
	{
		clicked = b;
		locX = (int) (x);
		locY = (int) (y);
	}
	
	public void setBordered(boolean b)
	{
		bordered = b;
	}
	
	public boolean getBordered()
	{
		return bordered;
	}
	
	public void setFocusable(boolean b)
	{
		focusable = b;
	}
	
	public void setParented()
	{
		prime = (subs.size()>0) ? true : false;
	}
	
	public byte getType()
	{
		return type;
	}
	
	public boolean getPrime()
	{
		return prime;
	}
	
	public boolean getFocusable()
	{
		return focusable;
	}
	
	public void setLocX(int x)
	{
		locX = x;
	}
	
	public int getLocX()
	{
		return locX;
	}

	public void setLocY(int y)
	{
		locY = y;
	}
	
	public int getLocY()
	{
		return locY;
	}
	
	
	public void dispose()
	{
		this.dispose();
	}
}
