package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

public class uiScrollPanel extends uiPanel
{
	private uiButton Up, Down;
	private int Selected = -1, count = 0, viewing = 0;
	
	public uiScrollPanel(float x, float y, float w, float h)
	{
		super(x,y,w,h,true);
		this.type = 6;
		Up = new uiButton(VRect.getX()+VRect.getWidth()+16,VRect.getY()+VRect.getHeight()-16,32,32,"▲ ",true);
		Down = new uiButton(VRect.getX()+VRect.getWidth()+16,VRect.getY()+16,32,32,"▼ ",true);
	}
	
	public uiButton createButtonFromString(String s)
	{
		uiButton b;
		boolean BL1 = s.equalsIgnoreCase("load"), BL2 =  s.equalsIgnoreCase("create");
		if(BL1)
		{
			b = new uiButton(VRect.getX()+VRect.getWidth()/2+64,VRect.getY()-16,96,32,s,true);
		}else if(BL2)
		{
			b = new uiButton(VRect.getX()+VRect.getWidth()/2-64,VRect.getY()-16,96,32,s,true);
		}
		else
		{
			b = new uiButton(VRect.getX()+VRect.getWidth()/2+5,VRect.getY()+(VRect.getHeight()-4)-(1+count)*32,VRect.getWidth()-42,32,s,true);
			subs.add(b);
			subs.get(count).setParented();
			count++;
		}
		return b;
	}
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		font = g.getFont();
		
		if(Up.getClicked())
		{
			scrollUp();
			Up.setClicked(false);
		}
		if(Down.getClicked())
		{
			scrollDown();
			Down.setClicked(false);
		}
		for(uiBase b : subs)
		{
			if(b.getClicked())
			{
				setSelected(subs.indexOf(b));
			}
		}
		
		g.shape.setProjectionMatrix(cam.combined);
		g.shape.begin(ShapeType.Line);
			Gdx.gl.glLineWidth(2);
			g.shape.setColor(uiColor);
			g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth()+32,VRect.getHeight());
		g.shape.end();
		
		if(subs.size()>3)
		{
			for(int i = viewing; i<viewing+3; i++)
			{
				if(i<=subs.size()-1)
				{
					uiButton b = (uiButton) subs.get(i);
					b.draw(g,cam);
				}
			}
			Up.draw(g,cam);
			Down.draw(g,cam);
		}
		else
		{
			for(uiBase b : subs)
			{
				b.draw(g,cam);
			}
		}

	}
	
	public void setSelected(int s)
	{
		if(s<=-1)
		{
			Selected = -1;
		}
		else
		{
			Selected = s;
		}
	}
	
	public void scrollUp()
	{
		if(viewing!=0)
		{
			viewing--;
			for(uiBase b : subs)
			{
				Rectangle rect = b.getVRect();
				rect.setY(rect.getY()-rect.height);
			}
		}
	}
	
	public void scrollDown()
	{
		if(viewing!=subs.size()-3)
		{
			viewing++;
			for(uiBase b : subs)
			{
				Rectangle rect = b.getVRect();
				rect.setY(rect.getY()+rect.height);
			}
		}
	}
	
	public uiButton getUpButton()
	{
		return Up;
	}
	
	public uiButton getDownButton()
	{
		return Down;
	}

	public int getViewing() 
	{
		return viewing;
	}

	public void setViewing(int v) 
	{
		viewing = v;
	}

	public int getSelected() 
	{
		return Selected;
	}
	
	public void clear()
	{
		count = 0;
		Selected = -1;
		viewing = 0;
		subs.clear();
	}
	
	public void reset()
	{
		viewing = 0;
		Selected = 0;
	}
}
