package com.mygdx.game;

import com.badlogic.gdx.Input.Keys;
import com.mygdx.SimpleUIPack.InputProcessorBase;

public class InputProcessorField extends InputProcessorBase
{
	private final ScreenField screen;
	private boolean up, down, left, right, firing;

	public InputProcessorField(ScreenField screen)
	{
		super(screen);
		this.screen = screen;
	}

	@Override
	public void setActive(boolean b)
	{
		// forget held keys, their release may go to another screen
		up = down = left = right = firing = false;
		super.setActive(b);
	}

	@Override
	public boolean keyDown(int k)
	{
		if(!getActive()) return false;
		if(k == Keys.ESCAPE)
		{
			screen.save();
			screen.getMainApp().triggerAction("openMainMenu");
			return true;
		}
		if(k == Keys.E)
		{
			screen.dock();
			return true;
		}
		if(k == Keys.B)
		{
			screen.startStation();
			return true;
		}
		if(k == Keys.F)
		{
			screen.toggleFog();
			return true;
		}
		return press(k, true) || super.keyDown(k);
	}

	@Override
	public boolean keyUp(int k)
	{
		return getActive() && (press(k, false) || super.keyUp(k));
	}

	private boolean press(int k, boolean held)
	{
		if(k == Keys.W || k == Keys.UP) up = held;
		else if(k == Keys.S || k == Keys.DOWN) down = held;
		else if(k == Keys.A || k == Keys.LEFT) left = held;
		else if(k == Keys.D || k == Keys.RIGHT) right = held;
		else if(k == Keys.SPACE) firing = held;
		else return false;
		screen.setKeys(up, down, left, right, firing);
		return true;
	}
}
