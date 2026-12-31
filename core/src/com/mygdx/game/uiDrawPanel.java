package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

public class uiDrawPanel extends uiPanel
{
	TexturePixmapHandler pmh;
	private Color curC;
	private uiSlider zoomSlider, xSlider, ySlider;
	private boolean drawable = true;
	private float px, py;
	
	public uiDrawPanel(float x, float y)
	{
		super(x,y,258,258);
		curC = new Color(1,1,1,1);
		this.type = 9;
		pmh = new TexturePixmapHandler();
		px = x;
		py = y;
		pmh.newUIPixmap(x, y);
		zoomSlider = new uiSlider(x-136,y,1,4);
		xSlider = new uiSlider(x+128,y-136,0,128);
		ySlider = new uiSlider(x+160,y,0,128);
		
		zoomSlider.startMin();
		ySlider.startMin();
		
		xSlider.horizontal();
		xSlider.startMin();
		
		this.add(xSlider);
		this.add(ySlider);
		this.add(zoomSlider);
	}
	public void redraw()
	{
		pmh.newUIPixmap(px, py);
	}
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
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
		zoomSlider.draw(g,cam);
		xSlider.draw(g,cam);
		ySlider.draw(g,cam);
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
}
