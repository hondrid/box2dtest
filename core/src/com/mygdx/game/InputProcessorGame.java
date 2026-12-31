package com.mygdx.game;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;

public class InputProcessorGame extends InputProcessorBase 
{
	/*
	 * Expand to have another active boolean check for if UI typing is active.
	 */
	ScreenGame gs;
	private float pMove = 0f, pTurn = 0f;
	@SuppressWarnings("unused")
	private uiButton resume, Exit;
	private int resoHeight = Gdx.graphics.getHeight();
	
	public InputProcessorGame(final ScreenGame screen) 
	{
		super(screen);
		gs = screen;
		resume = (uiButton) gs.getElements().get(0);
		Exit = (uiButton) gs.getElements().get(1);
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
	/*
	@Override
	public boolean touchDown(int x, int y, int pointer, int button)
	{
		y =  resoHeight-y;
		if(resume.getBounds().contains(x,y)&&button==Buttons.LEFT)
		{
			resume.setClicked(true);
			gs.setPause(false);
			return true;
		}
		else if(Exit.getBounds().contains(x,y)&&button==Buttons.LEFT)
		{
			Exit.setClicked(true);
			gs.dispose();
			Gdx.app.exit();
			return true;
		}
		else
		{
			return true;
		}
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) 
	{
		resume.setClicked(false);
		Exit.setClicked(false);
		return true;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) 
	{
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean mouseMoved(int x, int y) 
	{
		y =  resoHeight-y;
		if(resume.getBounds().contains(x,y))
		{
			resume.setHovering(true);
			return true;
		}
		else if(Exit.getBounds().contains(x,y))
		{
			Exit.setHovering(true);
			return true;
		}
		else
		{
			resume.setHovering(false);
			Exit.setHovering(false);
			return true;
		}
	}*/
	@Override
	public boolean touchDown(int x, int y, int pointer, int button) 
	{
		y =  resoHeight-y;
		boolean r = false;
		for(uiBase b : gs.getElements())
		{
			r = inboundsC(b,x,y,button);
		}
		return r;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) 
	{
		for(uiBase b : gs.getElements())
		{
			b.setClicked(false);
		}
		return true;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) 
	{
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean mouseMoved(int x, int y) 
	{
		y =  resoHeight-y;
		boolean r = false;
		for(uiBase b : gs.getElements())
		{
			r = inboundsH(b,x,y);
		}
		return r;
	}
	public boolean inboundsH(uiBase b, int x, int y)
	{
		if(b.getVRect().contains(x,y))
		{
			b.setHovering(true);
			return true;
		}
		else
		{
			b.setHovering(false);
			return false;
		}
	}
	public boolean inboundsC(uiBase b, int x, int y, int c)
	{
		if(b.getVRect().contains(x,y)&&c==Buttons.LEFT)
		{
			b.setClicked(true);
			return true;
		}
		else
		{
			b.setClicked(false);
			return false;
		}
	}

	@Override
	public boolean scrolled(float amountX, float amountY) 
	{
		// TODO Auto-generated method stub
		return false;
	}

}
