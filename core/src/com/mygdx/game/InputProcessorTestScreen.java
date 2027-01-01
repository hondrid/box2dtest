package com.mygdx.game;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.mygdx.SimpleUIPack.InputProcessorBase;

public class InputProcessorTestScreen extends InputProcessorBase
{

	private float pMove = 0f, pTurn = 0f;
	ScreenTest TS;
	private int holdPointer;
	public InputProcessorTestScreen(ScreenTest tScreen) 
	{
		super(tScreen);
		TS = tScreen;
	}

	@Override
	public boolean keyDown(int k) 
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
			default :
				pTurn = 0f;
				pMove = 0f;
				break;
		}
		TS.movePlayer(pMove,pTurn);
		return true;
	}

	@Override
	public boolean keyUp(int k) 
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
		TS.movePlayer(pMove,pTurn);
		return true;
	}

	@Override
	public boolean keyTyped(char character) 
	{
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) 
	{
		if(button==Buttons.LEFT)
		{
			TS.reveal(screenX, screenY);
			holdPointer = pointer;
			return true;
		}
		return false;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
		// TODO Auto-generated method stub
		if(button == Buttons.LEFT)
		{
			holdPointer = 0;
			return true;
		}
		return false;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
		
		if(holdPointer==pointer)
		{
			TS.reveal(screenX, screenY);
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean scrolled(float amountX, float amountY) {
		// TODO Auto-generated method stub
		return false;
	}

}
