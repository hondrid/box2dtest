package com.mygdx.game;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Gdx;
import com.mygdx.SimpleUIPack.InputProcessorBase;

public class InputProcessorGame extends InputProcessorBase 
{
	/*
	 * Expand to have another active boolean check for if UI typing is active.
	 */
	ScreenGame gs;
	private float pMove = 0f, pTurn = 0f;
	
	public InputProcessorGame(final ScreenGame screen) 
	{
		super(screen);
		gs = screen;
	}

	@Override
	public boolean keyDown(int k) 
	{
		if(this.getActive())
		{
			switch(k)
			{
			
				case Keys.A : 
					pTurn = 1f;	
					break;
				case Keys.D :
					pTurn = -1f;
					break;
				case Keys.W :
					pMove = 0.01f;
					break;
				case Keys.S :
					pMove = -0.01f;
					break;
				case Keys.ESCAPE :
						if(!gs.getPaused())
						{
							gs.setPause(true);
						}
						else if(gs.getPaused())
						{
							gs.setPause(false);
						}
					break;
				case Keys.F1 : 
					if(!gs.getDebug())
					{
						gs.setDebug(true);
					}
					else if (gs.getDebug())
					{
						gs.setDebug(false);
					}
					break;
				case Keys.SPACE :
						gs.getShip().stop();
					break;
				default :
					pTurn = 0f;
					pMove = 0f;
					break;
			}
			gs.movePlayer(pMove,pTurn);
			
			return true;
		}
		else
		{
			return false;
		}
	}

	@Override
	public boolean keyUp(int k) 
	{
		if(this.getActive())
		{
			switch(k)
			{
			
				case Keys.A : 
					pTurn = 0f;	
					break;
				case Keys.D :
					pTurn = 0f;
					break;
				case Keys.W :
					pMove = 0f;
					break;
				case Keys.S :
					pMove = 0f;
					break;
				default :
					pTurn = 0f;
					pMove = 0f;
					break;
			}
			gs.movePlayer(pMove,pTurn);
			return true;
		}
		else
		{
			return false;
		}
	}

	@Override
	public boolean keyTyped(char character) 
	{
		// TODO Auto-generated method stub
		return false;
	}
	// The buttons only exist while the game is paused.
	@Override
	public boolean touchDown(int x, int y, int pointer, int button) 
	{
		return gs.getPaused() && super.touchDown(x, y, pointer, button);
	}

	@Override
	public boolean mouseMoved(int x, int y) 
	{
		return gs.getPaused() && super.mouseMoved(x, y);
	}

	@Override
	public boolean touchDragged(int x, int y, int pointer) 
	{
		return false;
	}

	@Override
	public boolean scrolled(float amountX, float amountY) 
	{
		return false;
	}
}
