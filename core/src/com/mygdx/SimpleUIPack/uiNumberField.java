package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiNumberFieldDef;

public class uiNumberField extends uiTextField
{

	private uiButton Up, Down;
	private int curValue, minV, maxV;
	
	public uiNumberField(float x, float y, int n, ArrayList<Object> data)
	{
		super(x, y, 64, 32, ""+n, data);
		this.type = ui.NumberField;
		Up = new uiButton(8+VRect.getWidth(),VRect.getHeight()-6,12,12,"▲",true,data);
		Down = new uiButton(8+VRect.getWidth(),6,12,12,"▼",true,data);
		Up.setFontScale(0.5f);
		Down.setFontScale(0.5f);
		curValue = n;
		
		add(Up);
		add(Down);
	}
	
	public uiNumberField(float x, float y, int n, int min, int max, ArrayList<Object> data)
	{
		super(x, y, 64, 32, ""+n, data);
		this.type = ui.NumberField;
		Up = new uiButton(8+VRect.getWidth(), VRect.getHeight()-6, 12, 12, "▲", true, data);
		Down = new uiButton(8+VRect.getWidth(),6,12,12,"▼",true,data);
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
		
		add(Up);
		add(Down);
	}
	
	@Override
	public void draw()
	{
		if(Up.clicked)
		{
			//this.setClicked(true);
			if((maxV-minV)==0||curValue<=maxV)
			{
				curValue++;
			}
			Up.setClicked(false);
		}
		if(Down.clicked)
		{
			//this.setClicked(true);
			if((maxV-minV)==0||curValue>=minV)
			{
				curValue--;
			}
			Down.setClicked(false);
		}
		setLabel(""+curValue);
		for(uiBase s : subs)
		{
			s.draw();
		}
		super.draw();
		//Up.draw();
		//Down.draw();
	}
	public void setLabel(int s)
	{
		setLabel(""+s);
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
		draw();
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
	
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(button==Buttons.LEFT)
		{
			if(subs.size()!=0)
			{
				for(uiBase b : subs)
				{
					if(b.contains(x, y))
					{
						b.setClicked(true);
						if(!ip.clickedContains(b))
						{
							ip.addClickedElement(b);
						}
						rb = true;
					}
					else
					{
						b.setClicked(false);
						rb = false;
					}
				}
			}
			if(contains(x,y))
			{
				setClicked(true);
				rb = true;
			}
		}
		return rb;
	}
	
	@Override
	public void updateSubs(Rectangle r)
	{

		initVRect(new Rectangle(r.x+VRect.x+VRect.width/2, r.y+VRect.y ,VRect.width, VRect.height));
		
		Up.initVRect(new Rectangle(VRect.x+VRect.width+2, VRect.y+20, 12, 12));
		Down.initVRect(new Rectangle(VRect.x+VRect.width+2, VRect.y, 12, 12));
		
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiNumberFieldDef d = (uiNumberFieldDef) def;
		uiNumberField e = this;
		if(d.initLabel!=0)
		{
			e.setLabel(d.initLabel);
		}
	}
}
