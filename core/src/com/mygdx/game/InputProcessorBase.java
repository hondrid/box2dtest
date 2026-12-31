package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

public class InputProcessorBase extends InputAdapter
{
	/*
	 * expand this to handle any key press based UI elements.
	 */
	private ScreenBase scr;
	private ArrayList<uiBase> elements = new ArrayList<uiBase>();
	private int resoHeight = Gdx.graphics.getHeight();
	private boolean active, BACK;
	private String typedText = "";
	
	public InputProcessorBase(final ScreenBase s)
	{
		scr = s;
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
			for(uiBase b : elements)
			{
				if(b.type==4)
				{
					if(b.clicked)
					{
						typedText = ((uiTextField)b).getLabel();
						if(c!='')
						{
							
							typedText += c;
							((uiTextField)b).setLabel(typedText);
							return true;
						}
						else
						{
							if(typedText.length()>=1)
							{
								String newLabelText = typedText.substring(0, typedText.length()-1);
								((uiTextField)b).setLabel(newLabelText);
								typedText = newLabelText;
								return true;
							}
							else
							{
								((uiTextField)b).setLabel("");
								return true;
							}
						}
					}
				}
				else if(b.type==8)
				{
					typedText = ((uiNumberField)b).getLabel();
					if(c=='')
					{
						if(typedText.length()>=1)
						{
							if(typedText.contains("-")&&typedText.length()==2)
							{
								String newLabelText = typedText.substring(1, typedText.length());
								((uiNumberField)b).setLabel(newLabelText);
								typedText = newLabelText;
								return true;
							}
							else
							{
								String newLabelText = typedText.substring(0, typedText.length()-1);
								((uiNumberField)b).setLabel(newLabelText);
								typedText = newLabelText;
								return true;
							}
						}
						else
						{
							((uiNumberField)b).setLabel("");
							return true;
						}
					}
					else
					{
						try
						{
							String t = ""+c;
							int typedInt = Integer.parseInt(t);
							typedText += ""+typedInt;
							((uiNumberField)b).setLabel(typedText);
							return true;
						}
						catch(NumberFormatException e)
						{
							return true;
						}
					}
				}
			}
		}
		return false;
	}
	
	@Override
	public boolean touchDown(int x, int y, int pointer, int button) 
	{
		boolean r = false;
		if(active)
		{
			y =  resoHeight-y;
			for(uiBase b : getElements())
			{
				r = inboundsC(b,x,y,button);
			}
		}
		else
		{
			r = false;
		}
		return r;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) 
	{
		if(active)
		{
			for(uiBase b : getElements())
			{
				if(b.getType()!=4)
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
	public boolean touchDragged(int x, int y, int pointer) 
	{
		boolean r = false;
		if(active)
		{
			y = resoHeight-y;
			for(uiBase b : getElements()) 
			{
				if(b.draggable)
				{
					r = inboundsD(b,x,y,pointer);
				}
				else
				{
					r = false;
				}
			}
		}
		else
		{
			r = false;
		}
		return r;
	}

	@Override
	public boolean mouseMoved(int x, int y) 
	{
		boolean r = false;
		if(active)
		{
			y =  resoHeight-y;
			for(uiBase b : getElements())
			{
				r = inboundsH(b,x,y);
			}
		}
		else
		{
			r = false;
		}
		return r;
	}
	
	public boolean inboundsH(uiBase b, int x, int y)
	{
		if(active)
		{
			if(b.contains(x,y))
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
		else
		{
			return false;
		}
	}
	
	public boolean inboundsC(uiBase b, int x, int y, int c)
	{
		if(b.contains(x,y)&&c==Buttons.LEFT)
		{
			if(b.type==0||b.type==9||b.type==10)
			{	
				((uiPanel)b).setClicked(true,x,y);
			}
			else
			{
				b.setClicked(true);
			}
			return true;
		}
		else
		{
			b.setClicked(false);
			return false;
		}
	}
	
	public boolean inboundsD(uiBase b, int x, int y, int c)
	{
		if(c==Buttons.LEFT)
		{
			b.move(x, y);
			return true;
		}
		else
		{
			return false;
		}
	}
	@Override
	public boolean scrolled(float amountX, float amountY) 
	{
		// TODO Auto-generated method stub
		return false;
	}
	
	public void setBACK(boolean b)
	{
		BACK = b;
	}
	public boolean isBACK()
	{
		return BACK;
	}
	
	public boolean getActive()
	{
		return active;
	}
	
	public void setActive(boolean a)
	{
		setElements(scr.getElements());
		active = a;
		if(!a)
		{
			for(uiBase b : getElements())
			{
				b.setClicked(false);
			}
		}
	}
	
	public ScreenBase getScreen()
	{
		return scr;
	}
	public ArrayList<uiBase> getElements()
	{
		return elements;
	}
	public void setElements(ArrayList<uiBase> elements)
	{
		this.elements = elements;
	}
}
