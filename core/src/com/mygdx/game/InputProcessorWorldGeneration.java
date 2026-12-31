package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;

public class InputProcessorWorldGeneration extends InputProcessorBase
{
	uiButton Create;
	uiTextField worldName;
	private int resoHeight = Gdx.graphics.getHeight();
	private String LabelText = "";
	
	public InputProcessorWorldGeneration(final ScreenWorldGeneration wgs) 
	{
		super(wgs);
		Create = (uiButton) wgs.getElements().get(0);
		worldName = (uiTextField) wgs.getElements().get(2);
	}
	@Override
	public boolean keyDown(int k) 
	{
		if(this.getActive())
		{
			if(k!=Keys.BACKSPACE)
			{
				setBACK(false);
				return true;
			}
			else
			{
				setBACK(true);
				return true;
			}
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
			if(k>=0)
			{
				if(k==Keys.BACKSPACE)
				{
					setBACK(true);
					return true;
				}
				else
				{
					setBACK(false);
					return true;
				}
			}
			return false;
		}
		else
		{
			return false;
		}

	}

	@Override
	public boolean keyTyped(char c)
	{
		if(this.getActive())
		{
			if(worldName.getClicked())
			{
				if(c!='')
				{
					LabelText += c;
					worldName.setLabel(LabelText);
					return true;
				}
				else
				{
					if(LabelText.length()>=1)
					{
						String newLabelText = LabelText.substring(0, LabelText.length()-1);
						worldName.setLabel(newLabelText);
						LabelText = newLabelText;
						return true;
					}
					else
					{
						worldName.setLabel("");
						return true;
					}
				}
			}
			return false;
		}
		else
		{
			return false;
		}
	}
	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) 
	{
		if(this.getActive())
		{
			for(uiBase b : getElements())
			{
				if(b==worldName)
				{
					
				}
				else
				{
					b.setClicked(false);
				}
			}
			return true;
		}
		else
		{
			return false;
		}
	}
	
	@Override
	public void setActive(boolean a)
	{
		super.setActive(a);
		if(!a)
		{
			LabelText = "";
		}
	}
}
