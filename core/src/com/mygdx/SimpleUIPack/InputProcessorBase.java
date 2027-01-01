package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;

import Main.ApothecaryGuide.SimpleUIPack.*;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;

public class InputProcessorBase extends InputAdapter
{
	/*
	 * expand this to handle any key press based UI elements.
	 */
	private Screens scr;
	private ScreenBase screen;
	private ArrayList<uiBase> clickedElements = new ArrayList<uiBase>(), elementsUnclicked = new ArrayList<uiBase>();
	private int resoHeight = Gdx.graphics.getHeight();
	private boolean active, BACK, touchUpDone = false;
	private String typedText = "";
	public Vector3 camPos = new Vector3(0,0,0), moveDirection = new Vector3(0,0,0), offset = new Vector3(0,0,0);
	private float zoom = 1f;
	
	public InputProcessorBase(ScreenBase s)
	{
		screen = s;
		scr = s.info;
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
		if(active)
		{
			for(uiBase b : clickedElements)
			{
				if(b.type==ui.TextField)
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
				else if(b.type==ui.NumberField)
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
		Vector3 pos = new Vector3(x,y,0);
		screen.getCamera().unproject(pos);
		boolean r = false;
		if(active)
		{
			setTouchUpDone(false);
			y =  resoHeight-y;
			camPos.x = x+moveDirection.x;
			camPos.y = y+moveDirection.y;
			for(uiBase b : screen.getElements())
			{
				if(b.getParentScreen()==scr)
				{
					r = inboundsC(b,pos.x,pos.y,button);
				}
			}
		}
		else
		{
			r = false;
		}
		return r;
	}

	//needs redo to fix textfields.
	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) 
	{
		for(uiBase b : clickedElements)
		{
			elementsUnclicked.add(b);
			b.setClicked(false);
		}
		//System.out.println("UNCLICKED: "+elementsUnclicked);
		for(uiBase b : elementsUnclicked)
		{
			clickedElements.remove(b);
		}
		return elementsUnclicked.size()==0 ? true : false;
	}

	@Override
	public boolean touchDragged(int x, int y, int pointer) 
	{
		boolean r = false;
		if(active)
		{
			//System.out.println("DRAG CHECK");
			y = resoHeight-y;
			for(uiBase b : screen.getElements()) 
			{
				r = inboundsD(b,x,y,pointer);
			}
			moveDirection.x = (camPos.x - x)/2;
			moveDirection.y = (camPos.y - y)/2;
			screen.translateCamera(moveDirection.x, moveDirection.y);
			offset.x += moveDirection.x;
			offset.y += moveDirection.y;
			camPos.x = x;
			camPos.y = y;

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
		Vector3 pos = new Vector3(x,y,0);
		screen.getCamera().unproject(pos);
		boolean r = false;
		if(active)
		{
			y =  resoHeight-y;
			//System.out.println(x+", "+y+offset);
			for(uiBase b : screen.getElements())
			{
				r = inboundsH(b, pos.x, pos.y);
			}
		}
		else
		{
			r = false;
		}
		return r;
	}
	
	private boolean inboundsH(uiBase b, float x, float y) 
	{
		return inboundsH(b,(int)x,(int)y);
	}

	public boolean inboundsH(uiBase b, int x, int y)
	{
		
		boolean hit = false;
		
		if(b.subs!=null)
		{
			for(uiBase sb : b.subs)
			{
				hit = sb.type.uiClass.cast(sb).contains(x, y);
			}
		}
		hit = b.type.uiClass.cast(b).contains(x, y);
		return hit;
	}
	
	public boolean inboundsC(uiBase b, float x, float y, int c)
	{
		return inboundsC(b,(int)x,(int)y,c);
	}
	
	
	public boolean inboundsC(uiBase b, int x, int y, int c)
	{
		boolean hit = false;
		if(b.getParentScreen()==scr)
		{
			hit = b.type.uiClass.cast(b).uiClickCheck(x, y, this, c);
		}
		if(hit)
		{
			//System.out.println(clickedElements);
			if(!clickedContains(b))
			{
				clickedElements.add(b);
			}
			if(screen.getMainApp().debug)
			{
				System.out.println("Clicked "+b+" on page "+scr.type);
			}
		}
		return hit;
	}
	
	public boolean inboundsD(uiBase b, int x, int y, int c)
	{
		boolean r = false;
		if(c==Buttons.LEFT)
		{
			//System.out.println(b+" draggable? "+b.draggable+" subs? "+b.hasSubs());
			if(b.hasSubs())	
			{
				for(uiBase sb : b.subs)
				{
					//System.out.println("\t"+sb+" draggable? "+sb.draggable+" subs? "+sb.hasSubs());
					if(sb.draggable)
					{
						if(sb.type==ui.Slider||sb.type==ui.Slider2D)
						{
							r = ((uiSlider)sb).uiClickCheck(x, y, this, c);
						}
					}
				}
			}
			if(b.type==ui.TabbedPanel)
			{
				uiTabbedPanel tb = (uiTabbedPanel)b;
				if(tb.getDrawnSubs().size()!=0)
				{
					for(uiBase ssb : tb.getDrawnSubs())
					{
						System.out.println("\t"+ssb+" draggable? "+ssb.draggable+" subs? "+ssb.hasSubs());
						if(ssb.draggable)
						{
							if(ssb.type==ui.Slider||ssb.type==ui.Slider2D)
							{
								r = ((uiSlider)ssb).uiClickCheck(x, y, this, c);
							}
						}
						if(ssb.hasSubs())
						{
							for(uiBase sssb : ssb.subs)
							{
								System.out.println("\t"+sssb+" draggable? "+sssb.draggable+" subs? "+sssb.hasSubs());
								if(sssb.draggable)
								{
									if(sssb.type==ui.Slider||sssb.type==ui.Slider2D)
									{
										r = ((uiSlider)sssb).uiClickCheck(x, y, this, c);
									}
								}
							}
						}
					}
				}
			}
		}
		else
		{
			r = true;
		}
		return r;
	}
	@Override
	public boolean scrolled(float amountX, float amountY) 
	{
		if(active)
		{
			zoom = screen.zoomCamera(amountY);
			return true;
		}
		else
		{
			return false;
		}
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
		active = a;
		if(!a)
		{
			for(uiBase b : screen.getElements())
			{
				b.setClicked(false);
			}
		}
	}
	
	public Screens getScreen()
	{
		return scr;
	}

	public boolean isTouchUpDone()
	{
		return touchUpDone;
	}

	public void setTouchUpDone(boolean touchUpDone)
	{
		this.touchUpDone = touchUpDone;
	}
	
	public void addClickedElement(uiBase ele)
	{
		clickedElements.add(ele);
	}
	
	public boolean clickedContains(uiBase ele)
	{
		return clickedElements.contains(ele);
	}
}
