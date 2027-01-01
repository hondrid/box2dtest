package com.mygdx.game;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.mygdx.SimpleUIPack.InputProcessorBase;

public class InputProcessorInterior extends InputProcessorBase
{
	private final ScreenInterior screen;
	private boolean up, down, left, right;

	public InputProcessorInterior(ScreenInterior screen)
	{
		super(screen);
		this.screen = screen;
	}

	@Override
	public void setActive(boolean b)
	{
		up = down = left = right = false;
		super.setActive(b);
	}

	@Override
	public boolean keyDown(int k)
	{
		if(!getActive()) return false;
		if(k == Keys.E)
		{
			screen.use();
			return true;
		}
		if(k == Keys.ESCAPE)
		{
			screen.getMainApp().triggerAction("undock");
			return true;
		}
		if(k >= Keys.NUM_1 && k <= Keys.NUM_9)
		{
			screen.select(k - Keys.NUM_1);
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
		else return false;
		screen.setKeys(up, down, left, right);
		return true;
	}

	@Override
	public boolean touchDown(int x, int y, int pointer, int button)
	{
		if(getActive() && (button == Buttons.LEFT || button == Buttons.RIGHT) && screen.click(x, y, button == Buttons.RIGHT))
		{
			return true;
		}
		return super.touchDown(x, y, pointer, button);
	}
}
