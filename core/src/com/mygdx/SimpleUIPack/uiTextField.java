package com.mygdx.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiTextFieldDef;

public class uiTextField extends uiButton
{
	private boolean set;
	private String initLabel = "", label = "";
	private BitmapFont font;
	private boolean labelUpdate = false;
	private int checks = 0;
	
	public uiTextField(float x, float y, float w, float h, String s, ArrayList<Object> data) 
	{
		super(x, y, w, h, data);
		this.type = ui.TextField;
		label = s;
		initLabel = s;
		setToggable(true);
	}
	
	public uiTextField(float x, float y, float w, float h, String s, boolean b, ArrayList<Object> data)
	{
		super(x, y, w, h, b, data);
		this.type = ui.TextField;
		label = s;
		initLabel = s;
		setToggable(true);
	}
	public uiTextField(Rectangle r, ArrayList<Object> data)
	{
		this(r.x, r.y, r.width, r.height, "", true, data);
	}

	@Override
	public void draw()
	{
		MainApp g;
		OrthographicCamera cam;
		if(Parent!=null)
		{
			g = (MainApp) Parent.GetApp()[0];
			cam = (OrthographicCamera) Parent.GetApp()[1];
			uiColor = g.getUiColor();
		}
		else
		{
			g = getMainApp();
			cam = getCamera();
			uiColor = g.getUiColor();
		}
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
			if(!isSet()||label.length()==0)
			{
				label = initLabel;
				setLayout(font,label);
			}
			setRegion(regions.get(0));
			g.shape.setColor(uiColor);
		}
		else if(!clicked&&hovering)
		{
			if(!isSet()||label.length()==0)
			{
				label = initLabel;
				setLayout(font,label);
			}
			setRegion(regions.get(1));
			g.shape.setColor(uiColor);
		}
		else if(clicked&&!hovering)
		{
			if(!isSet())
			{
				label = "";
				setLayout(font,label);
			}
			setRegion(regions.get(2));
			g.shape.setColor(uiColorD);
		}
		else if(clicked&&hovering)
		{
			if(!isSet())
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
			if(!isSet())
			{
				font.setColor(Color.GRAY);
			}
			else
			{
				font.setColor(uiColor);
			}
			font.getData().setScale(fontScale,fontScale);
			font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-fontScale*layout.width/2,VRect.getY()+VRect.getHeight()/2+12*fontScale);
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
			setSet(true);
			label = s;
		}
		else
		{
			setSet(false);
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
		setSet(false);
	}

	public boolean isSet()
	{
		return set;
	}

	public void setSet(boolean set)
	{
		this.set = set;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiTextFieldDef d = (uiTextFieldDef) def;
		uiTextField e = this;
		// initLabel is the placeholder, unless "set" says it is a real value.
		if(d.initLabel!=null)
		{
			e.initLabel = d.initLabel;
			e.label = d.initLabel;
		}
		e.setSet(d.set);
	}
	
}
