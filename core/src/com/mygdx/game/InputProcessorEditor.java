package com.mygdx.game;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.math.Vector3;
import com.mygdx.SimpleUIPack.InputProcessorBase;
import com.mygdx.SimpleUIPack.uiDrawPanel;

public class InputProcessorEditor extends InputProcessorBase
{
	private final ScreenEditor screen;
	private boolean painting;
	private int pointerPainting, lastX, lastY, value;

	public InputProcessorEditor(ScreenEditor screen)
	{
		super(screen);
		this.screen = screen;
	}

	@Override
	public boolean touchDown(int x, int y, int pointer, int button)
	{
		// the buttons and the name field still see every click
		boolean used = super.touchDown(x, y, pointer, button);
		uiDrawPanel canvas = screen.getCanvas();
		Vector3 pos = screen.getCamera().unproject(new Vector3(x, y, 0));
		if(getActive() && button == Buttons.LEFT && screen.pickPaint(pos.x, pos.y))
		{
			return true;
		}
		if(getActive() && !painting && (button == Buttons.LEFT || button == Buttons.RIGHT)
				&& canvas.getVRect().contains(pos.x, pos.y))
		{
			painting = true;
			pointerPainting = pointer;
			value = button == Buttons.RIGHT ? 0 : screen.brushValue();
			lastX = canvas.columnAt(pos.x);
			lastY = canvas.rowAt(pos.y);
			canvas.stroke(lastX, lastY, lastX, lastY, value);
			return true;
		}
		return used;
	}

	@Override
	public boolean touchDragged(int x, int y, int pointer)
	{
		if(painting && pointer == pointerPainting)
		{
			uiDrawPanel canvas = screen.getCanvas();
			Vector3 pos = screen.getCamera().unproject(new Vector3(x, y, 0));
			int cx = canvas.columnAt(pos.x), cy = canvas.rowAt(pos.y);
			canvas.stroke(lastX, lastY, cx, cy, value);
			lastX = cx;
			lastY = cy;
			return true;
		}
		return super.touchDragged(x, y, pointer);
	}

	@Override
	public boolean touchUp(int x, int y, int pointer, int button)
	{
		if(pointer == pointerPainting)
		{
			painting = false;
		}
		return super.touchUp(x, y, pointer, button);
	}
}
