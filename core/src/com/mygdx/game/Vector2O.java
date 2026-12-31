package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;

public class Vector2O extends Vector2
{
	private static int rwidth2 = Gdx.graphics.getWidth()/2, rheight2 = Gdx.graphics.getHeight()/2;
	public Vector2O()
	{
		super();
	}
	
	public Vector2O(float x, float y)
	{
		super(x+rwidth2, y+rheight2);
	}
	
	public Vector2O(Vector2 v)
	{
		super(v.x+rwidth2, v.y+rheight2);
	}
	
	public Vector2 set(float x, float y)
	{
		return super.set(x+rwidth2,y+rheight2);
	}
	
}
