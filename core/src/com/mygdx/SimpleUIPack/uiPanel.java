package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiPanelDef;

public class uiPanel extends uiBase
{
	private int locX, locY;
	public boolean bordered = false, prime = false;
	
	public uiPanel() 
	{
		super();
		this.type = ui.Panel;
	}
	public uiPanel(Rectangle rect, ArrayList<Object> data)
	{
		super(rect,data);
		this.type = ui.Panel;
	}
	
	public uiPanel(Rectangle rect, boolean f, ArrayList<Object> data)
	{
		super(rect,data);
		this.type = ui.Panel;
		focusable = f;
	}
	
	@Override
	public void draw()
	{
		MainApp g = (MainApp) super.GetApp()[0];
		OrthographicCamera cam = (OrthographicCamera) super.GetApp()[1];
		if(focusable)
		{
			g.shape.setProjectionMatrix(cam.combined);
			borderedCheck(g);
		}
		else
		{
			g.shape.setProjectionMatrix(cam.combined);
			borderedCheck(g);
		}
	}
	
	public void borderedCheck(MainApp g)
	{
		if(bordered)
		{
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.setColor(uiColor);
				g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
			g.shape.end();
		}
		for(uiBase b : subs)
		{
			b.type.uiClass.cast(b).draw();
		}
	}
	
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(subs!=null)
		{
			for(uiBase uib : subs)
			{
				rb = uib.type.uiClass.cast(uib).uiClickCheck(x, y, ip, button);
				if(rb)
				{
					if(!ip.clickedContains(uib))
					{
						ip.addClickedElement(uib);
					}
					if(debug)
					{
						System.out.println(" Click Trace: "+uib+" clicked inside "+this);
					}
				}
			}
		}
		if(super.contains(x,y))
		{
			rb = true;
		}
		return rb;
	}

	public void setHovering(boolean b)
	{
		hovering = b;
		if(focusable)
		{
			if(hovering)
			{
				setRegion(regions.get(1));
			}
			else
			{
				setRegion(regions.get(0));
			}
		}
		else
		{
			setRegion(regions.get(0));
		}
	}
	
	public void setClicked(boolean b, int x, int y)
	{
		clicked = b;
		locX = (int) (x);
		locY = (int) (y);
	}
	
	public void setBordered(boolean b)
	{
		bordered = b;
	}
	
	public boolean getBordered()
	{
		return bordered;
	}
	
	public void setParented()
	{
		prime = (subs.size()>0) ? true : false;
	}
	
	public ui getType()
	{
		return type;
	}
	
	public boolean getPrime()
	{
		return prime;
	}
	
	public void setLocX(int x)
	{
		locX = x;
	}
	
	public int getLocX()
	{
		return locX;
	}

	public void setLocY(int y)
	{
		locY = y;
	}
	
	public int getLocY()
	{
		return locY;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiPanelDef b = (uiPanelDef) def;
		uiPanel p = this;
		if(b.focusable) {p.setFocusable(b.focusable);}
		if(b.bordered)	{p.setBordered(b.bordered);}
		configureSubs(def);
	}
}
