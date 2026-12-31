package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

public class uiSlider extends uiButton
{
	private float min, max, startLoc, value = 0, value2 = 0, length = 64;
	private Rectangle moveBounds;

	public uiSlider(float x, float y, int min, int max)
	{
		super(x,y,12,16,true);
		this.type = 2;
		draggable = true;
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
		VRect = super.getVRect();
		value = max;
		value2 = max;
	}
	
	public uiSlider(float x, float y, int min, int max, float l)
	{
		this(x,y,min,max);
		length = l;
		initMoveBounds(x,y);
	}
	
	public void initMoveBounds(float x, float y)
	{
		if(this.HLocked&&!this.VLocked)
		{
			moveBounds = new Rectangle(x-VRect.width/2,y-(length-VRect.height)+min,12,length);
		}
		else if(this.VLocked&&!this.VLocked)
		{
			moveBounds = new Rectangle(x-(length-VRect.width)+min,y,length,12);
		}
		else if(!this.HLocked&&!this.VLocked)
		{
			moveBounds = new Rectangle(x-(length-VRect.width/2),y-(length-VRect.height),length,length);
		}
	}
	
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		float loc, loc2;
		//draw the button
		super.draw(g, cam);
	
		
		if(this.HLocked&&!this.VLocked)
		{
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.setColor(uiColor);
				if(VRect.y>moveBounds.y)
				{
					g.shape.line(moveBounds.x+moveBounds.width/2, moveBounds.y,
						moveBounds.x+moveBounds.width/2, VRect.y);
				}
				if((VRect.y+VRect.height)<(moveBounds.y+moveBounds.height))
				{
					g.shape.line(moveBounds.x+moveBounds.width/2, VRect.y+VRect.height,
						moveBounds.x+moveBounds.width/2, moveBounds.y+moveBounds.height);
				}
				loc = (((VRect.y+VRect.height/2)-moveBounds.y)/moveBounds.height);
				value = min + (max - min)*loc;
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
				loc = (((VRect.x+VRect.width/2)-moveBounds.x)/moveBounds.width);
				value = min + (max - min)*loc;
			g.shape.end();
		}
		else
		{
			
			loc = (((VRect.y+VRect.height/2)-moveBounds.y)/moveBounds.height);
			value = min + (max - min)*loc;
			loc2 = (((VRect.x+VRect.width/2)-moveBounds.x)/moveBounds.width);
			value2 = min + (max - min)*loc2;
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.setColor(uiColor);
				g.shape.rect(moveBounds);
			g.shape.end();
		}
	}
	
	@Override
	public void move(float x, float y)
	{
		if(moveBounds.contains(x,y))
		{
			super.move(x, y);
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
	
	public void setValue(float v)
	{
		
		//unfinished
		float y = moveBounds.y+(moveBounds.height*(v/max)-VRect.height/2);
		super.setPosition(VRect.getX(), y);
		value = v;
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
		float y = moveBounds.y+(moveBounds.height*(v2/max)-VRect.height/2);
		float x = moveBounds.x+(moveBounds.width*(v/max)-VRect.width/2);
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
		setWidth(16f);
		setHeight(12f);
		moveBounds = new Rectangle(VRect.getX()-(length-VRect.getWidth()),VRect.getY(),length,VRect.getHeight());
	}
	
	public void vertical()
	{
		this.horizontalLock(true);
		this.verticalLock(false);
		setWidth(12f);
		setHeight(16f);
		moveBounds = new Rectangle(VRect.getX(),VRect.getY()-(length-VRect.getHeight()),VRect.getWidth(),length);
	}
	
	public void unlocked()
	{
		this.horizontalLock(false);
		this.verticalLock(false);
		setWidth(12f);
		setHeight(12f);
		moveBounds = new Rectangle(VRect.getX()-(length-VRect.getWidth()),VRect.getY()-(length-VRect.getHeight()),length,length);
	}
	
	public void startMin()
	{
		value = min;
		value2 = min;
		if(this.HLocked&&!this.VLocked)
		{
			this.setPosition(this.getX(), this.getY()-(length-VRect.getHeight()));
		}
		else if(this.VLocked&&!this.HLocked)
		{
			this.setPosition(this.getX()-(length-VRect.getWidth()), this.getY());
		}
		else
		{
			this.setPosition(this.getX()-(length-VRect.getWidth()), this.getY()-(length-VRect.getHeight()));
		}
	}
	public void startMax()
	{
		setValue(max);
		setValue2(max);
		if(this.HLocked&&!this.VLocked)
		{
			this.setPosition(this.getX(), this.getY()+6);
		}
		else if(this.VLocked&&!this.HLocked)
		{
			this.setPosition(this.getX(), this.getY());
		}
		else
		{
			this.setPosition(this.getX(), this.getY());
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
		else
		{
			this.setPosition(this.getX()-VRect.getWidth()/2-12, this.getY()-VRect.getHeight()/2-6);
		}
	}
}
