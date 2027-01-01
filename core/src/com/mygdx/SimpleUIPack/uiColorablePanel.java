package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiColorablePanelDef;

public class uiColorablePanel extends uiPanel
{
	protected Color background = new Color(0,0,0,1);
	protected boolean colored = true;
	
	public uiColorablePanel(Rectangle r,ArrayList<Object> data)
	{
		super(r,data);
		this.type = ui.ColorablePanel;
		focusable = false;
	}
	

	public uiColorablePanel(float x, float y, float w, float h, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,w,h),data);
		this.type = ui.ColorablePanel;
		focusable = false;
	}
	
	@Override
	public void draw()
	{
		MainApp g = (MainApp) Parent.GetApp()[0];
		OrthographicCamera cam = (OrthographicCamera) Parent.GetApp()[1];
		if(colored)
		{
			g.shape.setProjectionMatrix(cam.combined);
			g.shape.begin(ShapeType.Filled);
				g.shape.setColor(background);
				g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth()-1,VRect.getHeight()-1);
			g.shape.end();
		}
		super.draw();
	}
	
	public Color getBackground()
	{
		return background;
	}

	public void setBackground(Color c)
	{
		background = c;
	}
	
	public boolean getColored()
	{
		return colored;
	}
	
	public void setColored(boolean b)
	{
		colored = b;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiColorablePanelDef d = (uiColorablePanelDef) def;
		uiColorablePanel e = this;
		if(d.background!=null)
		{
			e.setBackground(d.background);
		}
		e.setColored(d.colored);
	}
}
