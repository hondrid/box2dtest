package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.uiButton;
import com.mygdx.SimpleUIPack.uiLabelPanel;
import com.mygdx.SimpleUIPack.uiScrollPanel;

public class ScreenWorldLoad extends ScreenBase
{

	private static final int FIRST_ITEM = 3; // the scroll panel's up, down and slider come first

	private final MainApp g;
	private uiScrollPanel worldsSelect;
	private uiLabelPanel selected;
	
	public ScreenWorldLoad(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
	}
	
	@Override
	protected void onBuilt()
	{
		worldsSelect = find("worlds");
		selected = find("selected");
	}

	public void loadSelected()
	{
		int world = selectedWorld();
		if(world>=0)
		{
			g.setCurrentWorld(world);
			g.changeScreen("Game");
		}
	}
	
	private int selectedWorld()
	{
		int world = worldsSelect.getSelected() - FIRST_ITEM;
		return (world>=0 && world<g.getWorldNames().size()) ? world : -1;
	}

	@Override
	public void render(float delta) 
	{
		if(first)
		{
			worldsSelect.clear();
			for(String s : g.getWorldNames())
			{
				uiButton item = new uiButton(0,0,worldsSelect.getVRect().width-8,32,s,true,worldsSelect.getAppData());
				worldsSelect.add(item);
			}
		}
		int world = selectedWorld();
		selected.setLabel(world>=0 ? g.getWorldNames().get(world) : "");
		
		ScreenUtils.clear(0, 0, 0, 1);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
			Backdrop.draw(g.batch);
		g.batch.end();
		super.render(delta);
	}
	
	@Override
	public void dispose() 
	{
	}
	
	@Override
	public void reset()
	{
		super.reset();
		worldsSelect.reset();
	}
}
