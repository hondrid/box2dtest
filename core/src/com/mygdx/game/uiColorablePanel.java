package com.mygdx.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

public class uiColorablePanel extends uiPanel
{
	private Color background = new Color(0,0,0,1);
	private boolean colored = true;
	public uiColorablePanel(float x, float y, float w, float h)
	{
		super(x,y,w,h);
		focusable = false;
		bordered = true;
	}
	
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		super.draw(g,cam);
		if(colored)
		{
			g.shape.setProjectionMatrix(cam.combined);
			g.shape.begin(ShapeType.Filled);
				g.shape.setColor(background);
				g.shape.rect(VRect.getX()-VRect.getWidth()/2,VRect.getY()-VRect.getHeight()/2,VRect.getWidth()-1,VRect.getHeight()-2);
			g.shape.end();
		}
	}

	public Color getBackground()
	{
		return background;
	}

	public void setBackground(Color c)
	{
		background = c;
	}
	
	public boolean getColored()
	{
		return colored;
	}
	
	public void setColored(boolean b)
	{
		colored = b;
	}
}
