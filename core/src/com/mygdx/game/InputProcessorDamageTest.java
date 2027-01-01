package com.mygdx.game;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector3;
import com.mygdx.SimpleUIPack.InputProcessorBase;

public class InputProcessorDamageTest extends InputProcessorBase
{
	// clicks below this height belong to the buttons
	private static final float BUTTON_STRIP = 100f;
	private final ScreenDamageTest screen;

	public InputProcessorDamageTest(ScreenDamageTest screen)
	{
		super(screen);
		this.screen = screen;
	}

	@Override
	public boolean touchDown(int x, int y, int pointer, int button)
	{
		Vector3 pos = screen.getCamera().unproject(new Vector3(x, y, 0));
		if(getActive() && button == Buttons.LEFT && pos.y > BUTTON_STRIP)
		{
			Vector3 hit = screen.getView().unproject(new Vector3(x, y, 0));
			screen.fire(hit.x, hit.y);
			return true;
		}
		return super.touchDown(x, y, pointer, button);
	}

	@Override
	public boolean keyDown(int k)
	{
		if(getActive() && k == Keys.R)
		{
			screen.resetShip();
			return true;
		}
		return super.keyDown(k);
	}
}
