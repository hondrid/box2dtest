package com.mygdx.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

public class uiTextField extends uiButton
{
	private boolean set;
	private String initLabel, label;
	private BitmapFont font;
	private boolean labelUpdate = false;
	
	public uiTextField(float x, float y, float w, float h, String s) 
	{
		super(x, y, w, h);
		this.type = 4;
		label = s;
		initLabel = s;
		setToggable(true);
	}
	
	public uiTextField(float x, float y, float w, float h, String s, boolean b)
	{
		super(x,y,w,h,b);
		this.type = 4;
		label = s;
		initLabel = s;
		setToggable(true);
	}
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		if(first)
		{
			font = g.getFont();
			setLayout(font,label);
			first = false;
		}
		
		if(labelUpdate)
		{
			setLayout(font,label);
			labelUpdate = false;
		}
		
		if(!clicked&&!hovering)
		{
			if(!set||label.length()==0)
			{
				label = initLabel;
				setLayout(font,label);
			}
			setRegion(regions.get(0));
			g.shape.setColor(uiColor);
		}
		else if(!clicked&&hovering)
		{
			if(!set||label.length()==0)
			{
				label = initLabel;
				setLayout(font,label);
			}
			setRegion(regions.get(1));
			g.shape.setColor(uiColor);
		}
		else if(clicked&&!hovering)
		{
			if(!set)
			{
				label = "";
				setLayout(font,label);
			}
			setRegion(regions.get(2));
			g.shape.setColor(uiColorD);
		}
		else if(clicked&&hovering)
		{
			if(!set)
			{
				label = "";
				setLayout(font,label);
			}
			setRegion(regions.get(2));
			g.shape.setColor(uiColorD);
		}
		
		if(label.equalsIgnoreCase(initLabel))
		{
			font.setColor(Color.LIGHT_GRAY);
		}
		
		g.shape.setProjectionMatrix(cam.combined);
		g.shape.begin(ShapeType.Line);
			g.shape.set(ShapeRenderer.ShapeType.Line);
			g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
		g.shape.end();
		
		g.batch.begin();
			g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
			if(!set)
			{
				font.setColor(Color.GRAY);
			}
			else
			{
				font.setColor(Color.CYAN);
			}
			font.getData().setScale(fontScale,fontScale);
			font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-fontScale*layout.width/2,VRect.getY()+VRect.getHeight()/2+10*fontScale);
			font.getData().setScale(1f,1f);
			font.setColor(uiColor);
		g.batch.end();
	}

	public void setLabel(String s)
	{
		if(s.length()>0)
		{
			if(!label.equalsIgnoreCase(s))
			{
				labelUpdate = true;
			}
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

	public void setLabelUpdate(boolean b)
	{
		labelUpdate = b;
	}
	
	public boolean getLabelUpdate()
	{
		return labelUpdate;
	}
	
	public void reset() 
	{
		label = initLabel;
		set = false;
	}
}
