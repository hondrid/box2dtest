package com.mygdx.game;

import com.badlogic.gdx.graphics.OrthographicCamera;

public class uiLabelPanel extends uiColorablePanel
{
	private String label;
	public uiLabelPanel(float x, float y, float w, float h, String l)
	{
		super(x, y, w, h);
		label = l;
		setColored(false);
	}
	
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{

		super.draw(g, cam);
		font = g.getFont();
		font.setColor(uiColor);
		g.batch.begin();
			font.draw(g.batch,label,(VRect.getX())-label.length()*7,(VRect.getY())+10);
		g.batch.end();
	}
	
	public String getLabel()
	{
		return label;
	}
	
	public void setLabel(String l)
	{
		label = l;
	}
}
