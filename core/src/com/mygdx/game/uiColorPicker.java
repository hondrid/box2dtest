package com.mygdx.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;


/*
 * expand to have uiNumberFields.
 * 
 */
public class uiColorPicker extends uiPanel
{
	private boolean first = true;
	private uiButton select;
	private uiSlider hueSlider, picker;
	private uiColorablePanel choice;
	private uiNumberField Red, Green, Blue;
	private TexturePixmapHandler pmh;
	private Color c = new Color(1,1,1,1);
	public uiColorPicker(float x, float y)
	{
		super(x,y,258,258);
		this.type = 10;
		select = new uiButton(x,y-VRect.getHeight()/2-16,164,32,"Select Color",true);
		Red = new uiNumberField(x+VRect.getWidth()/2+64,y,0,0,255);
		Green = new uiNumberField(x+VRect.getWidth()/2+64,y+80,0,0,255);
		Blue = new uiNumberField(x+VRect.getWidth()/2+64,y+40,0,0,255);
		hueSlider = new uiSlider(x-160,y+128,0,360,255);
		picker = new uiSlider(x+VRect.getWidth()/2,y+VRect.getHeight()/2,0,1,255);
		choice = new uiColorablePanel(x+VRect.getWidth()/2-64,y+VRect.getHeight()/2+36,128,32);
		picker.unlocked();
		picker.startMin();
		pmh = new TexturePixmapHandler();
		pmh.newUIPixmap(x, y);
		pmh.setRotation(90);
		
		this.add(select);
		this.add(hueSlider);
		this.add(picker);
		this.add(choice);
		this.add(Red);
		this.add(Green);
		this.add(Blue);
	}
	
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		float curHue = hueSlider.getValue();
		if(first)
		{
			for(int i = 0; i<256; i++)
			{
				for(int j = 0; j<256; j++)
				{
					pmh.drawPixel(i,j,c.fromHsv(curHue,i/255f,j/255f));
				}
			}
			first = false;
		}
		

		for(int i = 0; i<256; i++)
		{
			for(int j = 0; j<256; j++)
			{
				pmh.drawPixel(i,j,c.fromHsv(curHue,i/255f,j/255f));
			}
		}
		
		choice.setBackground(c.fromHsv(curHue,picker.getValue(),picker.getValue2()));
		if(!Red.clicked&&!Green.clicked&&!Blue.clicked)
		{
			Red.setCurValue((int) (c.r*255));
			Green.setCurValue((int) (c.g*255));
			Blue.setCurValue((int) (c.b*255));
		}
		if(Red.clicked||Green.clicked||Blue.clicked)
		{
			c.set(Red.getCurValue()/255f,Green.getCurValue()/255f,Blue.getCurValue()/255f,1f);
			if(hueSlider.getValue()!=c.toHsv(HSV)[0])
			{
				hueSlider.setValue(c.toHsv(HSV)[0]);
			}
			if(picker.getValue()!=c.toHsv(HSV)[2]||picker.getValue2()!=c.toHsv(HSV)[1])
			{
				picker.setValues(c.toHsv(HSV)[2],c.toHsv(HSV)[1]);
			}
		}
		
		g.batch.begin();
			pmh.draw(g.batch);
		g.batch.end();
		
		select.draw(g,cam);
		hueSlider.draw(g,cam);
		picker.draw(g,cam);
		choice.draw(g,cam);
		Red.draw(g,cam);
		Green.draw(g,cam);
		Blue.draw(g,cam);
	}
	
	public float RGBtoHue(float r, float g, float b)
	{
		if(r>1)
		{
			r = r/255;
		}
		if(g>1)
		{
			g = g/255;
		}
		if(b>1)
		{
			b = b/255;
		}
		float max_val = Math.max(Math.max(r,g),b);
		float min_val = Math.min(Math.min(r,g), b);
		float diff = max_val - min_val;
		float h = 0;
	    if(max_val == min_val)
	    {
	        h = 0;
	    }
	    else if(max_val == r)
	    {
	        h = (60 * ((g-b)/diff) + 360) % 360;
	    }
	    else if (max_val == g)
	    {
	        h = (60 * ((b-r)/diff) + 120) % 360;
	    }
	    else if( max_val == b)
	    {
	        h = (60 * ((r-g)/diff) + 240) % 360;
	    }

	    return h;
	}
	
	public void setColor(int r, int g, int b)
	{
		c = new Color(r/255f,g/255f,b/255f,1);
		hueSlider.setValue(c.toHsv(HSV)[0]);
		picker.setValue(c.toHsv(HSV)[1]);
		picker.setValue2(c.toHsv(HSV)[2]);
	}
	
	public Color getColor()
	{
		return c.cpy();
	}
	
}
