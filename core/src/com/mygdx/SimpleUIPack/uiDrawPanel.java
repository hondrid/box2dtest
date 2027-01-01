package com.mygdx.SimpleUIPack;


import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

public class uiDrawPanel extends uiPanel
{
	TexturePixmapHandler pmh;
	private Color curC;
	private uiSlider zoomSlider, xSlider, ySlider;
	private boolean drawable = true;
	private float px, py;
	
	public uiDrawPanel(Rectangle r, ArrayList<Object> data)
	{
		this(r.x, r.y, data);
	}
	
	public uiDrawPanel(float x, float y, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,258,258),data);
		curC = new Color(1,1,1,1);
		this.type = ui.DrawPanel;
		pmh = new TexturePixmapHandler();
		px = x;
		py = y;
		pmh.newUIPixmap(x, y);
		zoomSlider = new uiSlider(x-40,y,1,4,data);
		xSlider = new uiSlider(x+97,y-40,0,128,data);
		ySlider = new uiSlider(x+282,y,0,128,data);
		
		zoomSlider.startMin();
		ySlider.startMin();
		
		xSlider.horizontal();
		xSlider.startMin();
		
		subs.add(xSlider);
		xSlider.setParent(this);
		subs.add(ySlider);
		ySlider.setParent(this);
		subs.add(zoomSlider);
		zoomSlider.setParent(this);
	}
	
	public void redraw()
	{
		pmh.newUIPixmap(px, py);
	}
	
	@Override
	public void draw()
	{
		MainApp g = getMainApp();
		OrthographicCamera cam = getCamera();
		if(zoomSlider.clicked)
		{
			setZoom(zoomSlider.getValue());
		}
		if(xSlider.clicked)
		{
			pmh.setTX((int) xSlider.getValue());
		}
		if(ySlider.clicked)
		{
			pmh.setTY((int)ySlider.getValue());
		}
		uiColor = Color.TEAL;
		if(clicked)
		{
			pmh.drawPixel(getLocX()-pmh.getTX(), getLocY()-pmh.getTY(), uiColor);
		}
		zoomSlider.draw();
		xSlider.draw();
		ySlider.draw();
		g.shape.setProjectionMatrix(cam.combined);
		g.shape.begin(ShapeType.Line);
			Gdx.gl.glLineWidth(1);
			g.shape.setColor(uiColor);
			g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth()+1,VRect.getHeight()+1);
		g.shape.end();
		
		g.batch.begin();
			pmh.draw(g.batch);
		g.batch.end();
	}
	
	// The sliders are already in screen coordinates; clicks on the canvas paint.
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		for(uiBase b : subs)
		{
			if(b.uiClickCheck(x, y, ip, button))
			{
				return true;
			}
		}
		if(button==com.badlogic.gdx.Input.Buttons.LEFT && drawable && VRect.contains(x, y))
		{
			setClicked(true, (int) x, (int) y);
			if(!ip.clickedContains(this))
			{
				ip.addClickedElement(this);
			}
			return true;
		}
		return false;
	}
	
	@Override
	public void translate(float dx, float dy)
	{
		super.translate(dx, dy);
		px += dx;
		py += dy;
		pmh.setXY(px, py);
	}
	
	@Override
	public int getLocX()
	{
		return (int) ((super.getLocX()-VRect.x));
	}
	
	@Override
	public int getLocY()
	{
		return (int) (VRect.height-(super.getLocY()-VRect.y));
	}
	
	public void setZoom(float z)
	{
		pmh.setZoom(z);
	}

	public boolean isDrawable()
	{
		return drawable;
	}
	public void setDrawable(boolean b)
	{
		drawable = b;
	}
	public void toggleDrawable()
	{
		if(drawable)
		{
			drawable = false;
		}
		else
		{
			drawable = true;
		}
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		
	}
}
