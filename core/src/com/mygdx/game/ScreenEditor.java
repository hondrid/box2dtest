package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.uiDrawPanel;

/*
 * Ideas for ship creation.
 * -Layer system 
 * 
 */
public class ScreenEditor extends ScreenBase 
{
	private uiDrawPanel drawPanel;

	public ScreenEditor(ArrayList<Object> data)
	{
		super(data);
	}
	
	@Override
	protected void onBuilt()
	{
		drawPanel = find("canvas");
	}
	
	@Override
	public void show() 
	{
		drawPanel.redraw();
	}

	@Override
	public void render(float delta)
	{
		ScreenUtils.clear(0, 0, 0, 1);
		super.render(delta);
	}
}
