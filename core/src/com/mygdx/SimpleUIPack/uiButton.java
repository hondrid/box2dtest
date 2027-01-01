package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiButtonDef;
public class uiButton extends uiBase
{
	public String label = "";
	public BitmapFont font;
	private boolean bordered = false, labeled = true;
	public GlyphLayout layout;
	public float fontScale = MA.getFont().getData().scaleX;
	
	public uiButton(Rectangle r, ArrayList<Object> data)
	{
		super(r,data);
		this.type = ui.Button;
		layout = new GlyphLayout();
		focusable = true;
	}
	
	public uiButton(Rectangle r, boolean b, ArrayList<Object> data)
	{
		super(r,data);
		this.type = ui.Button;
		layout = new GlyphLayout();
		focusable = true;
		bordered = b;
	}
	
	public uiButton(float x, float y, float w, float h, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,w,h),data);
		this.type = ui.Button;
		layout = new GlyphLayout();
		focusable = true;
	}
	public uiButton(float x, float y, float w, float h, boolean b, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,w,h),data);
		this.type = ui.Button;
		bordered = b;
		layout = new GlyphLayout();
		focusable = true;
	}
	public uiButton(float x, float y, float w, float h, String s, boolean b, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,w,h),data);
		this.type = ui.Button;
		bordered = b;
		label = s;
		layout = new GlyphLayout();
		focusable = true;
	}
	
	public uiButton(int x, int y, int w, int h, String s, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,w,h),data);
		this.type = ui.Button;
		bordered = false;
		label = s;
		layout = new GlyphLayout();
		focusable = true;
	}
	
	@Override
	public void draw()
	{
		MainApp g;
		OrthographicCamera cam;
		g = getMainApp();
		cam = getCamera();
		uiColor = g.getUiColor();

		if(first)
		{
			font = g.getFont();
			layout.setText(font, label);
			first = false;
		}
		
		if(getBordered())
		{
			if(!clicked&&!hovering)
			{
				g.shape.setColor(uiColor);
				font.setColor(uiColor);
			}
			else if(!clicked&&hovering)
			{
				g.shape.setColor(uiColorH);
				font.setColor(uiColorH);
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
				g.shape.rect(VRect);
			g.shape.end();
			
			g.batch.begin();
				font.getData().setScale(fontScale, fontScale);
				if(type!=ui.Checkbox)
				{
					font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-fontScale*layout.width/2, (VRect.getY()+VRect.getHeight()/2)+fontScale*10);
				}
				else
				{
					font.draw(g.batch, label, VRect.getX()+4, VRect.getY()+VRect.getHeight()-fontScale*layout.height/2+4);
				}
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
		super.draw();
	}
	
	public void setLabel(String s)
	{
		label = s;
		draw();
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
	
	public boolean getBordered()
	{
		return bordered;
	}
	
	public void setBordered(boolean b)
	{
		bordered = b;	
	}
	
	public void setWaitTime(int waitTime)
	{
		
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiButtonDef d = (uiButtonDef) def;
		uiButton b = this;
		b.setFocusable(true);
		b.setBordered(d.bordered);
		if(d.label!=null) {b.setLabel(d.label);}
		if(d.action!=null)
		{
			b.setAction(d.action);
		}
	}
	
	public void dispose()
	{
		this.dispose();
	}

}
