package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;

// The layout does all the work: the color picker applies its own color.
public class ScreenSettings extends ScreenBase
{
	public ScreenSettings(ArrayList<Object> data)
	{
		super(data);
	}

	@Override
	public void render(float delta) 
	{
		ScreenUtils.clear(0, 0, 0, 1);
		super.render(delta);
	}
}
