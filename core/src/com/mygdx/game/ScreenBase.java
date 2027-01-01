package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;

import Main.ApothecaryGuide.SimpleUIPack.uiBase;

public class ScreenBase implements Screen
{
	public ArrayList<uiBase> elements = new ArrayList<uiBase>();
	public boolean first = true;
	
	public int rwidth = Gdx.graphics.getWidth(), rheight = Gdx.graphics.getHeight(), 
		rwidth2 = Gdx.graphics.getWidth()/2, rheight2 = Gdx.graphics.getHeight()/2;
	@Override
	public void show()
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void render(float delta)
	{
		// TODO Auto-generated method stub
		if(first)
		{
			first = false;
		}
		
	}

	@Override
	public void resize(int width, int height)
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void pause()
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void resume()
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void hide()
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void dispose()
	{
		// TODO Auto-generated method stub
		
	}

	public ArrayList<uiBase> getElements()
	{
		return elements;
	}
	
	public void setUiColor(Color c)
	{
		for(uiBase b : elements)
		{
			b.setUiColor(c);
		}
	}
	
	public void reset()
	{
		first = true;
	}
	
	public void setFirst(boolean b)
	{
		first = b;
	}
	
	public boolean getFirst()
	{
		return first;
	}
}
