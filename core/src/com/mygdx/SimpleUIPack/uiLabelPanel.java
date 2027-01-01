package com.mygdx.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiLabelPanelDef;

public class uiLabelPanel extends uiColorablePanel
{
	public BitmapFont font;
	private String label = "";
	public ArrayList<String> linesList = new ArrayList<String>();
	protected Color textColor = uiColor;
	protected GlyphLayout layout;
	public float fontScale = 1f;
	
	
	public uiLabelPanel(Rectangle r, ArrayList<Object> data)
	{
		super(r, data);
		this.type = ui.LabelPanel;
		
		font = getMainApp().getFont();
	}
	
	
	public uiLabelPanel(float x, float y, float w, float h, String l, ArrayList<Object> data)
	{
		super(x, y, w, h, data);
		this.type = ui.LabelPanel;
		label = l;
		layout = new GlyphLayout(font, label);
		wrapText(label, font, VRect.width);
		if(debug)
		{
			System.out.println(linesList.size());
		}
	}
	
	@Override
	public void draw()
	{
		MainApp g;
		OrthographicCamera cam;

		g = getMainApp();
		cam = getCamera();
		uiColor = getUiColor();
		
		super.draw();

		g.shape.setProjectionMatrix(cam.combined);
		font.getData().setScale(fontScale, fontScale);
		font.setColor(textColor);
		g.batch.begin();
			int offset = 1;
			Rectangle temp = new Rectangle();
			for(String s : linesList)
			{
				layout.setText(font, s);
				temp.set(VRect.x+4, (VRect.y+VRect.height-fontScale*offset*layout.height/2)-fontScale*offset*layout.height, layout.width, layout.height+2);
				font.draw(g.batch, s, temp.x, temp.y+fontScale*layout.height);
				offset++;
			}
		g.batch.end();
		font.getData().setScale(1f, 1f);
		font.setColor(uiColor);
	}

	
	public void setLabelAndLayout(String label)
	{
		this.label = label;
		layout = new GlyphLayout(font, label);
		wrapText(label, font, VRect.width);
		if(debug)
		{
			System.out.println(this+" label set "+linesList.size()+", "+linesList);
		}
	}
	
	
	public void wrapText(String text, BitmapFont font, float maxWidth) 
	{
		linesList.clear();
		font.setColor(Color.WHITE);
	    StringBuilder currentLine = new StringBuilder();
	    String[] words = text.split(" ");

	    for (String word : words) 
	    {
	        String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
	        GlyphLayout layout = new GlyphLayout(font, testLine);

	        if (layout.width > maxWidth) 
	        {
	            if (currentLine.length() > 0) 
	            {
	                linesList.add(currentLine.toString());
	            }
	            currentLine.setLength(0);
	            currentLine.append(word);
	        }
	        else 
	        {
	            if (currentLine.length() > 0) 
	            {
	            	currentLine.append(" ");
	            }
	            currentLine.append(word);
	        }
	    }

	    if (currentLine.length() > 0) 
	    {
	        linesList.add(currentLine.toString());
	    }


	}
	
	
	public void rewrap()
	{
		wrapText(label, font, VRect.width);
	}
	
	
	public void setLabel(String l)
	{
		if(!l.equals(label))
		{
			setLabelAndLayout(l);
		}
	}
	public GlyphLayout getLayout()
	{
		return layout;
	}
	public void setFontScale(float f)
	{
		fontScale = f;
	}

	public Color getTextColor()
	{
		return textColor;
	}

	public void setTextColor(Color c)
	{
		textColor = c;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiLabelPanelDef d = (uiLabelPanelDef) def;
		uiLabelPanel e = this;
		if(d.label!=null)
		{
			e.setLabelAndLayout(d.label);
		}
		if(d.fontScale!=0)
		{
			e.setFontScale(d.fontScale);
		}
		if(d.textColor!=null)
		{
			Color tempColor = Color.valueOf(d.textColor);
			e.setTextColor(tempColor);
		}
		e.setColored(d.colored);
		e.setBordered(d.bordered);
		configureSubs(def);
	}
}
