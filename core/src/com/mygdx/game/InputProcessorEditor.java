package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Input.Buttons;

public class InputProcessorEditor extends InputProcessorBase 
{
	ScreenEditor m;
	private int resoHeight = Gdx.graphics.getHeight();
	public InputProcessorEditor(final ScreenEditor m)
	{
		super(m);
		this.m = m;
	}
}
