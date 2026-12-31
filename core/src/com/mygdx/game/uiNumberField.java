package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.OrthographicCamera;

public class uiNumberField extends uiTextField
{

	private uiButton Up, Down;
	private int curValue, minV, maxV;
	
	public uiNumberField(float x, float y, int n)
	{
		super(x, y, 64, 32, ""+n);
		this.type = 8;
		Up = new uiButton(x-VRect.getWidth(),y-VRect.getHeight()+3*VRect.getHeight()/4,12,12,"▲",true);
		Down = new uiButton(x-VRect.getWidth(),y-VRect.getHeight()/2+VRect.getHeight()/4,12,12,"▼",true);
		Up.setFontScale(0.5f);
		Down.setFontScale(0.5f);
		curValue = n;
		
		this.add(Up);
		this.add(Down);
	}
	
	public uiNumberField(float x, float y, int n, int min, int max)
	{
		super(x,y,64,32,""+n);
		Up = new uiButton(x+VRect.getWidth()/2+8,y-VRect.getHeight()/2+3*VRect.getHeight()/4,12,12,"▲",true);
		Down = new uiButton(x+VRect.getWidth()/2+8,y-VRect.getHeight()/2+VRect.getHeight()/4,12,12,"▼",true);
		Up.setFontScale(0.5f);
		Down.setFontScale(0.5f);
		minV = min;
		maxV = max;
		curValue = n;
		if(maxV>=10)
		{
			if(maxV>=100)
			{
				if(maxV>=1000)
				{
					setWidth(80);
					if(maxV>=10000)
					{
						setWidth(96);
						if(maxV>=100000) 
						{
							setWidth(112);
							if(maxV>=1000000)
							{
								setWidth(128);
							}
						}
					}
				}
			}
		}
		
		this.add(Up);
		this.add(Down);
	}
	
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		if(Up.clicked)
		{
			this.setClicked(true);
			if((maxV-minV)==0||curValue<=maxV)
			{
				curValue++;
			}
			Up.setClicked(false);
		}
		if(Down.clicked)
		{
			this.setClicked(true);
			if((maxV-minV)==0||curValue>=minV)
			{
				curValue--;
			}
			Down.setClicked(false);
		}
		setLabel(""+curValue);
		super.draw(g,cam);
		Up.draw(g,cam);
		Down.draw(g,cam);
	}
	
	@Override
	public void setLabel(String s)
	{
		if(s!="")
		{
			try
			{
				curValue = Integer.parseInt(s);
				if((curValue>=minV&&curValue<=maxV)||(maxV-minV)==0)
				{
					super.setLabel(""+curValue);
				}
			}
			catch(NumberFormatException e)
			{
				System.out.println("Not an integer");
			}
		}
		else
		{
			curValue = 0;
			super.setLabel("");
		}
	}
	
	public int getCurValue()
	{
		return curValue;
	}
	
	public void setCurValue(int cV)
	{
		curValue = cV;
	}
	
	public void addTo(ArrayList<uiBase> list)
	{
		list.add(this);
		list.add(Up);
		list.add(Down);
	}

	public int getMaxV()
	{
		return maxV;
	}

	public void setMaxV(int maxV)
	{
		this.maxV = maxV;
	}

	public int getMinV()
	{
		return minV;
	}

	public void setMinV(int minV)
	{
		this.minV = minV;
	}
}
