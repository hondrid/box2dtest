package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiCheckboxDef;

public class uiCheckbox extends uiButton
{
	private String text;
	
	public uiCheckbox(Rectangle r, ArrayList<Object> data)
	{
		super(r.x,r.y,32,32,true,data);
		this.type = ui.Checkbox;
		text = "";
	}
	
	
	public uiCheckbox(float x, float y, ArrayList<Object> data)
	{
		super(x,y,32,32,true,data);
		this.type = ui.Checkbox;
		text = "";
	}
	
	public uiCheckbox(float x, float y, String s, ArrayList<Object> data)
	{
		super(x,y,32,32,true,data);
		this.type = ui.Checkbox;
		text = s;
	}
	
	@Override
	public void draw()
	{
		super.draw();
		MainApp g;
		OrthographicCamera cam;
		BitmapFont font;
		if(Parent!=null)
		{
			g = (MainApp) Parent.GetApp()[0];
			cam = (OrthographicCamera) Parent.GetApp()[1];
			uiColor = Parent.getUiColor();
			font = g.getFont();
		}
		else
		{
			g = getMainApp();
			cam = getCamera();
			uiColor = getUiColor();
			font = g.getFont();
		}
		
		if(clicked)
		{
			if(this.label.length()==0)
			{
				this.setClicked(false);
				this.setLabel("X");
			}
			else
			{
				this.setClicked(false);
				this.setLabel("");
			}
		}
		
		g.batch.begin();
			g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
			font.setColor(uiColor);
			font.draw(g.batch,text,VRect.getX()+VRect.getWidth()+6,VRect.getY()+VRect.getHeight()-6);
		g.batch.end();
	}
	
	public void setText(String s)
	{
		text = s;
	}
	
	public String getText()
	{
		return text;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiCheckboxDef d = (uiCheckboxDef) def;
		uiCheckbox e = this;
		if(d.text!=null)
		{
			e.setText(d.text);
		}
	}
}
