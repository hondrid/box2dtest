package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
public class uiButton extends uiBase
{
	public String label = "";
	public BitmapFont font;
	private boolean bordered = false, labeled = true;
	public GlyphLayout layout;
	public float fontScale = 1f;
	
	public uiButton(float x, float y, float w, float h) 
	{
		super(x,y,w,h);
		this.type = 1;
		layout = new GlyphLayout();
	}
	
	public uiButton(float x, float y, float w, float h, boolean b)
	{
		super(x,y,w,h);
		this.type = 1;
		bordered = b;
		layout = new GlyphLayout();
	}
	
	public uiButton(float x, float y, float w, float h, String s, boolean b)
	{
		super(x,y,w,h);
		this.type = 1;
		bordered = b;
		label = s;
		layout = new GlyphLayout();
	}
	
	public uiButton(int x, int y, int w, int h, String s)
	{
		super(x,y,w,h);
		this.type = 1;
		bordered = false;
		label = s;
		layout = new GlyphLayout();
	}
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		super.draw(g, cam);
		if(first)
		{
			font = g.getFont();
			layout.setText(font, label);
			first = false;
		}
		
		if(bordered)
		{
			if(!clicked&&!hovering)
			{
				g.shape.setColor(uiColor);
				font.setColor(uiColor);
			}
			else if(!clicked&&hovering)
			{
				g.shape.setColor(uiColor);
				font.setColor(uiColor);
			}
			else if(clicked&&!hovering)
			{
				g.shape.setColor(uiColorD);
				font.setColor(uiColorD);
			}
			else if(clicked&&hovering)
			{
				g.shape.setColor(uiColorD);
				font.setColor(uiColorD);
			}
			
			g.shape.setProjectionMatrix(cam.combined);
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
			g.shape.end();
			
			g.batch.begin();
				font.getData().setScale(fontScale, fontScale);
				font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-fontScale*layout.width/2,(VRect.getY()+VRect.getHeight()/2)+fontScale*10);
				font.getData().setScale(1f,1f);
			g.batch.end();
		}
		else
		{
			g.batch.begin();
				font.setColor(Color.WHITE);
				font.getData().setScale(fontScale, fontScale);
				font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-fontScale*layout.width/2,(VRect.getY()+VRect.getHeight()/2)+fontScale*10);
				font.getData().setScale(1f,1f);
			g.batch.end();
		}
	}

	public void setLabel(String s)
	{
		label = s;
	}
	
	public String getLabel()
	{
		return label;
	}
	
	public void setLabeled(boolean b)
	{
		labeled = b;
	}
	
	public boolean getLabeled()
	{
		return labeled;
	}
	
	public void setWidth(float w)
	{
		VRect.setWidth(w);
	}
	
	public void setHeight(float h)
	{
		VRect.setHeight(h);
	}
	
	public float getFontScale()
	{
		return fontScale;
	}
	
	public void setFontScale(float f)
	{
		if(f>0f&&f<=4f)
		{
			fontScale = f;
		}
		else
		{
			if(f<=0)
			{
				fontScale = 0.01f;
			}
			else if(f>4f)
			{
				fontScale = 4f;
			}
		}
	}
	
	public void setLayout(BitmapFont f, String l)
	{
		layout = new GlyphLayout(f,l);
	}
	
	public void refresh()
	{
		first = true;
	}
	
	public void dispose()
	{
		this.dispose();
	}
}
