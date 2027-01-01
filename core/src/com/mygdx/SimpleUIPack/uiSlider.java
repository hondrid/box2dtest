package com.mygdx.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiSliderDef;

public class uiSlider extends uiButton
{
	public float min, max, startLoc, value = 0, value2 = 0, length = 64;
	public Rectangle moveBounds, safetyBounds;
	private boolean inverse = false, valueInv = false;
	
	public uiSlider(float x, float y, int min, int max, ArrayList<Object> data)
	{
		super(x,y,24,24,true,data);
		this.type = ui.Slider;
		draggable = true;
		setBordered(true);
		if(min<0)
		{
			this.min = -min;
		}
		else
		{
			this.min = min;
		}
		if(max<0)
		{
			this.max = -max;
		}
		else
		{
			this.max = max;
		}
		verticalLock(false);
		horizontalLock(true);
		initMoveBounds(x,y);
		//initVRect(super.getVRect());
		value = max;
		value2 = max;
	}
	
	public uiSlider(float x, float y, int min, int max, float l, ArrayList<Object> data)
	{
		this(x,y,min,max,data);
		length = l-VRect.height/2;
		initMoveBounds(x,y);
	}
	

	public void initMoveBounds(float x, float y)
	{
		if(this.HLocked&&!this.VLocked)
		{
			moveBounds = new Rectangle(x, y, VRect.width, length);
			setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.width*0.25f, moveBounds.y-moveBounds.height*0.05f, moveBounds.width*1.5f, length*1.1f));
		}
		else if(this.VLocked&&!this.HLocked)
		{
			moveBounds = new Rectangle(x, y, length, VRect.height);
			setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.width*0.05f, moveBounds.y-moveBounds.height*0.25f, length*1.1f, moveBounds.height*1.5f));
		}

		else if(!this.HLocked&&!this.VLocked)
		{
			//moveBounds = new Rectangle(x-(length-VRect.width/2),y/2-(length-VRect.height),length,length);
			moveBounds = new Rectangle(x-(length-VRect.width),y-(length-VRect.height),length,length);
			setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.x*0.01f,  moveBounds.y-moveBounds.y*0.01f, moveBounds.width*1.2f, moveBounds.height*1.2f));
		}
		if(inverse)
		{
			VRect.x = x;
			VRect.y = y+moveBounds.height-VRect.height;
		}
		else
		{
			VRect.x = x;
			VRect.y = y;
		}
	}
	
	@Override
	public void draw()
	{
		float loc, loc2;
		//draw the button

		super.draw();

		MainApp g = getMainApp();
		OrthographicCamera cam = getCamera();
		
		if(debug&&debugDraw)
		{
			g.shape.begin(ShapeType.Line);
				g.shape.setColor(Color.RED);
				g.shape.rect(safetyBounds);
				g.shape.rect(moveBounds);
				g.shape.setColor(uiColor);
			g.shape.end();
		}
		
		if(this.type!=ui.Slider2D)
		{
			
			if(this.HLocked&&!this.VLocked)
			{
				g.shape.begin(ShapeType.Line);
					Gdx.gl.glLineWidth(1);
					g.shape.setColor(uiColor);
					if(VRect.y>moveBounds.y)
					{
						g.shape.line(moveBounds.x+VRect.width/2, moveBounds.y,
							moveBounds.x+VRect.width/2, VRect.y);
					}
					if((VRect.y+VRect.height)<(moveBounds.y+moveBounds.height))
					{
						g.shape.line(moveBounds.x+VRect.width/2, VRect.y+VRect.height,
							moveBounds.x+VRect.width/2, moveBounds.y+moveBounds.height);
					}
				g.shape.end();
			}
			else if(!this.HLocked&&this.VLocked)
			{
				g.shape.begin(ShapeType.Line);
					Gdx.gl.glLineWidth(1);
					g.shape.setColor(uiColor);
					if(VRect.x>moveBounds.x)
					{
						g.shape.line(moveBounds.x, moveBounds.y+moveBounds.height/2,
							VRect.x, moveBounds.y+moveBounds.height/2);
					}
					if((VRect.x+VRect.width)<(moveBounds.x+moveBounds.width))
					{
						g.shape.line(VRect.x+VRect.width, moveBounds.y+moveBounds.height/2,
							moveBounds.x+moveBounds.width, moveBounds.y+moveBounds.height/2);
					}
				g.shape.end();
			}
		}
		/*
		else
		{
			
			//loc = (((VRect.y+VRect.height/2)-moveBounds.y)/moveBounds.height);
			//value = min + (max - min)*loc;
			//loc2 = (((VRect.x+VRect.width/2)-moveBounds.x)/moveBounds.width);
			//value2 = min + (max - min)*loc2;
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.setColor(uiColor);
				g.shape.rect(moveBounds);
			g.shape.end();
		}*/
	}
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(button==Buttons.LEFT)
		{
			if(safetyBounds.contains(x,y))
			{
				rb = true;
				if(this.HLocked&&!this.VLocked)
				{
					move(VRect.x, y+VRect.height, moveBounds);
				}
				else if(!this.HLocked&&this.VLocked)
				{
					move(x+VRect.width/2, VRect.y, moveBounds);
				}
				else
				{
					move(x-VRect.width/2, y-VRect.height/2, moveBounds);
				}
				calcValue();
				setClicked(true);
				super.setClicked(true);
				ip.addClickedElement(this);
				return true;
			}
			else
			{
				setClicked(false);
				rb = false;
				return rb;
			}
		}
		return rb;
	}

	@Override
	public boolean move(float x, float y, Rectangle moveBounds)
	{
		Rectangle temp = new Rectangle();
		if(!HLocked&&!VLocked)
		{
			VRect.setPosition(x, y);
			return true;
		}
		else if(!HLocked&&VLocked)
		{
			VRect.setPosition(x-VRect.getWidth(), VRect.y);
			return true;
		}
		else if(HLocked&&!VLocked)
		{
			if(moveBounds.contains(x,y))
			{
				VRect.setPosition(VRect.x, y-VRect.getHeight());
				return true;
			}
			else
			{
				VRect.setPosition(VRect.x, moveBounds.y+moveBounds.height-VRect.height/2);
				return false;
			}
		}
		else
		{
			VRect.setPosition(VRect.x, VRect.y);
			return false;
		}
	}

	public float getStartLoc()
	{
		return startLoc;
	}

	public void setStartLoc(byte s)
	{
		startLoc = s;
	}

	public float getMin()
	{
		return min;
	}

	public void setMin(float m)
	{
		min = m;
	}

	public float getMax()
	{
		return max;
	}

	public void setMax(float m)
	{
		max = m;
	}
	
	public float getValue()
	{
		return value;
	}
	
	private float clamp(float val, float min, float max) 
	{
	    return Math.max(min, Math.min(max, val));
	}
	
	public void calcValue()
	{
		float v = 0;
	    if (HLocked && !VLocked)
	    {
	        float centerY = VRect.y + VRect.height / 2f;
	        float top = moveBounds.y + moveBounds.height - VRect.height / 2f;
	        float bottom = moveBounds.y + VRect.height / 2f;

	        float normalized = (centerY - bottom) / (top - bottom);
	        normalized = clamp(normalized, 0f, 1f);

	        // Apply inversion if EITHER inverse or valueInv is set, but not both
	        boolean isFlipped = inverse ^ valueInv;
	        v = isFlipped ? max * (1f - normalized) : max * normalized;

	        setValue(v);
	    }
		else if(!this.HLocked&&this.VLocked)
		{
	        float centerX = VRect.x + VRect.width / 2f;
	        float right = moveBounds.x + moveBounds.width - VRect.width / 2f;
	        float left = moveBounds.x + VRect.width / 2f;
			
	        // Normalized center position from 0 (bottom) → 1 (top)
	        float normalized = (centerX - left) / (right - left);
	        normalized = clamp(normalized, 0f, 1f);

	        // Inverse flips 0↔1 mapping
	        v = inverse ? max * (1f - normalized) : max * normalized;

	        setValue(v);
		}
		else
		{
		    float vX = 0f;
		    float vY = 0f;

		    // Calculate normalized X and Y independently
		    if (!inverse)
		    {
		        vX = max * ((VRect.x - moveBounds.x + VRect.width / 2f) / (moveBounds.width - VRect.width));
		        vY = max * ((VRect.y - moveBounds.y + VRect.height / 2f) / (moveBounds.height - VRect.height));
		    }
		    else
		    {
		        // Inverse Y (top = 0)
		        vX = max * ((VRect.x - moveBounds.x + VRect.width / 2f) / (moveBounds.width - VRect.width));
		        vY = max * (1f - ((VRect.y - moveBounds.y + VRect.height / 2f) / (moveBounds.height - VRect.height)));
		    }

		    setValues(vY, vX);
		}
	}
	
	public void setValue(float v)
	{
		if (HLocked && !VLocked)
	    {
	        v = clamp(v, 0, max);
	        float normalized = v / max;

	        boolean isFlipped = inverse ^ valueInv;
	        if (isFlipped)
	            normalized = 1f - normalized;

	        float y = moveBounds.y + normalized * (moveBounds.height - VRect.height);
	        super.setPosition(VRect.x, y);
	        value = v;
	    }
		else if(!HLocked&&VLocked)
		{
		    v = clamp(v, 0, max);
			
		    float normalized = v / max;
		    if (inverse)
		        normalized = 1f - normalized;
	
		    // Convert normalized position back into y coordinate
		    float x = moveBounds.x + normalized * (moveBounds.width - VRect.width);
	
		    super.setPosition(x, VRect.y);
		    value = v;
		}
		/*
		v = clamp(v, 0, max);
		float y = 0;
		if(!inverse)
		{
			y = moveBounds.y+(moveBounds.height*(v/max)-VRect.height/2);
		}
		else
		{
			y = Math.abs((moveBounds.y+moveBounds.height-VRect.height/2)-(moveBounds.height*(v/max))-VRect.height/2);
		}
		super.setPosition(VRect.x, y);
		value = v;*/
	}
	
	public float getValue2()
	{
		return value2;
	}
	
	public void setValue2(float v)
	{
		float x = moveBounds.x+(moveBounds.width*(v/max)-VRect.width/2);
		super.setPosition(x, VRect.getY());
		value2 = v;
	}
	
	public void setValues(float v, float v2)
	{
	    v = clamp(v, 0, max);
	    v2 = clamp(v2,0,max);

	    // Compute new positions
	    float x = moveBounds.x + (v2 / max) * (moveBounds.width - VRect.width);
	    float y;

	    if (!inverse)
	        y = moveBounds.y + (v / max) * (moveBounds.height - VRect.height);
	    else
	        y = moveBounds.y + moveBounds.height - VRect.height - (v / max) * (moveBounds.height - VRect.height);

	    super.setPosition(x, y);
	    value = v;
	    value2 = v2;
	}
	
	public float getLength()
	{
		return length;
	}
	
	public void setLength(float l)
	{
		length = l;
		initMoveBounds(VRect.getX(),VRect.getY());
	}
	
	
	public void horizontal()
	{
		this.horizontalLock(false);
		this.verticalLock(true);
		moveBounds = new Rectangle(VRect.x, VRect.y, VRect.width, length);
		setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.width*0.05f, moveBounds.y-moveBounds.height*0.25f, moveBounds.width*1.1f, length*1.5f));
	}
	
	public void vertical()
	{
		this.horizontalLock(true);
		this.verticalLock(false);
		moveBounds = new Rectangle(VRect.x, VRect.y, VRect.width, length);
		setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.width*0.25f, moveBounds.y-moveBounds.height*0.05f, moveBounds.width*1.5f, length*1.1f));
	}
	
	/*
	public void unlocked()
	{
		this.horizontalLock(false);
		this.verticalLock(false);
		setWidth(12f);
		setHeight(12f);
		if(Parent!=null)
		{
			initVRect(new Rectangle(Parent.VRect.getX()-16,Parent.VRect.getY(),12,12));
			moveBounds = new Rectangle(Parent.VRect.getX()+2,Parent.VRect.getY()+2,length,length);
		}
		else
		{
			moveBounds = new Rectangle(VRect.getX()-(length-VRect.getWidth()),VRect.getY()-(length-VRect.getHeight()),length,length);
		}
		setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.x*0.01f, moveBounds.y-moveBounds.y*0.01f, moveBounds.width*2f, moveBounds.height*1.2f));
	}*/
	
	public void startMin()
	{
		
		value = min;
		value2 = min;
		if(this.HLocked&&!this.VLocked)
		{
			if(!inverse)
			{
				this.setPosition(this.getX(), this.getY()-(length-VRect.getHeight()));
			}
			else
			{
				this.setPosition(this.getX(), this.getY()+VRect.getHeight());
			}
		}
		else if(this.VLocked&&!this.HLocked)
		{
			this.setPosition(this.getX()-(length-VRect.getWidth()), this.getY());
		}
		/*
		else
		{
			this.setPosition(this.getX()-(length-VRect.getWidth()), this.getY()-(length-VRect.getHeight()));
		}*/
	}
	
	public void startMax()
	{
		setValue(max);
		setValue2(max);
		if(Parent!=null)
		{
			if(this.HLocked&&!this.VLocked)
			{
				super.setPosition(this.getX(), this.getY()+6);
			}
			else if(this.VLocked&&!this.HLocked)
			{
				super.setPosition(this.getX(), this.getY());
			}
			/*
			else
			{
				super.setPosition(Parent.getX(), Parent.getY());
			}*/
		}
		else
		{
			if(this.HLocked&&!this.VLocked)
			{
				super.setPosition(this.getX(), this.getY()+6);
			}
			else if(this.VLocked&&!this.HLocked)
			{
				super.setPosition(this.getX(), this.getY());
			}
			/*
			else
			{
				super.setPosition(this.getX(), this.getY());
			}*/
		}
	}
	public void startMid()
	{
		setValue((float) (max*0.5));
		setValue2((float) (max*0.5));

		if(this.HLocked&&!this.VLocked)
		{
			this.setPosition(this.getX(), this.getY()-VRect.getHeight()/2-6);
		}
		else if(this.VLocked&&!this.HLocked)
		{
			this.setPosition(this.getX()-VRect.getWidth()/2-12, this.getY());
		}
		/*
		else
		{
			this.setPosition(this.getX()-VRect.getWidth()/2-12, this.getY()-VRect.getHeight()/2-6);
		}*/
	}

	public Rectangle getMoveBounds()
	{
		return moveBounds;
	}
	
	public void setMoveBounds(Rectangle moveBounds)
	{
		this.moveBounds = moveBounds;
	}
	
	public Rectangle getSafetyBounds()
	{
		return safetyBounds;
	}

	public void setSafetyBounds(Rectangle safetyBounds)
	{
		this.safetyBounds = safetyBounds;
	}
	
	public boolean getInverse()
	{
		return inverse;
	}

	public void setInverse(boolean b)
	{
		this.inverse = b;
	}

	public void setValueInv(boolean b) 
	{
		valueInv = b;	
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiSliderDef d = (uiSliderDef) def;
		uiSlider e = this;
		if(d.min!=0)
		{
			
		}
		if(d.max!=0)
		{
			
		}
		if(d.startLoc!=0)
		{
			
		}
		if(d.value!=0)
		{
			
		}
		if(d.length!=0)
		{
			
		}
		if(d.moveBounds!=null)
		{
			Rectangle rect = new Rectangle(d.moveBounds.x, d.moveBounds.y, d.moveBounds.width, d.moveBounds.height);
		}
		e.setInverse(d.inverse);
	}

	@Override
	public void translate(float dx, float dy)
	{
		super.translate(dx, dy);
		if(moveBounds!=null)
		{
			moveBounds.x += dx;
			moveBounds.y += dy;
		}
		if(safetyBounds!=null)
		{
			safetyBounds.x += dx;
			safetyBounds.y += dy;
		}
	}
}
