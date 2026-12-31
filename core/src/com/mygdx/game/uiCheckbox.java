package com.mygdx.game;

import com.badlogic.gdx.graphics.OrthographicCamera;

public class uiCheckbox extends uiButton
{
	private String text;
	
	public uiCheckbox(float x, float y)
	{
		super(x,y,32,32,true);
		this.type = 3;
	}
	
	public uiCheckbox(float x, float y, String s)
	{
		super(x,y,32,32,true);
		this.type = 3;
		text = s;
	}
	
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		if(clicked)
		{
			if(this.label.length()==0)
			{
				this.setClicked(false);
				this.setLabel("X");
			}
			else
			{
				this.setClicked(false);
				this.setLabel("");
			}
		}
		super.draw(g, cam);
		
		g.batch.begin();
			g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
			font.setColor(uiColor);
			font.draw(g.batch,text,VRect.getX()+VRect.getWidth()+2,VRect.getY()+VRect.getHeight()-2);
		g.batch.end();
	}
	
	public void setText(String s)
	{
		text = s;
	}
	
	public String getText()
	{
		return text;
	}
}
