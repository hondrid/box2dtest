package com.mygdx.game.oldUI;

import java.util.ArrayList;
import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.mygdx.game.MainApp;

/*
 * copy this over to the new UI type that uses extensions.
 * 
 * 
 */
public class pSelectionField extends PolygonSprite
{
	private static TextureAtlas atlas = new TextureAtlas("ButtonBase.atlas");//0 - default, 1 - hover, 2 - clicked.
	private Array<PolygonRegion> regions = new Array<PolygonRegion>(3);
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static Texture imgBase = new Texture("ButtonBase.png");
	private static TextureRegion tr = new TextureRegion(imgBase);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	
	private pButton Up, Down;
	private boolean clicked = false, hovering = false;
	private Rectangle VRect;
	private ArrayList<pButton> buttons = new ArrayList<pButton>();
	private BitmapFont font;
	private int Selected = -1, count = 0, viewing = 0;
	private Color borderColor = Color.CYAN;
	
	
	public pSelectionField()
	{
		super(pr);
		initField();
	}

	public pSelectionField(float x, float y, float w, float h) 
	{
		super(pr);
		VRect = new Rectangle(x,y,w,h);
		initField();
	}
	
	private void initField() 
	{
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		setRegion(regions.get(0));
		setOrigin(1,1);
		setX(VRect.getX());
		setY(VRect.getY());
		setScale(VRect.getWidth(),VRect.getHeight());	
		Up = new pButton(VRect.getX()+VRect.getWidth()-34,VRect.getY()+VRect.getHeight()-34,32,32,"▲ ",true);
		Down = new pButton(VRect.getX()+VRect.getWidth()-34,VRect.getY()+2,32,32,"▼ ",true);
		
		//buttons.add(Up);
		//buttons.add(Down);
	}
	public void createButtonFromString(String s)
	{
		count++;
		buttons.add(new pButton(VRect.getX()+5,VRect.getY()+(VRect.getHeight()-4)-count*32,VRect.getWidth()-42,32,s));
	}
	public void draw(MainApp g, OrthographicCamera cam)
	{
		font = g.getFont();
		
		if(Up.getClicked())
		{
			scrollUp();
			Up.setClicked(false);
		}
		if(Down.getClicked())
		{
			scrollDown();
			Down.setClicked(false);
		}
		for(pButton b : buttons)
		{
			if(b.getClicked())
			{
				setSelected(buttons.indexOf(b));
			}
		}
		
		g.shape.setProjectionMatrix(cam.combined);
		g.shape.begin(ShapeType.Line);
			Gdx.gl.glLineWidth(2);
			g.shape.setColor(borderColor);
			g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
		g.shape.end();
		
		if(buttons.size()>3)
		{
			for(int i = viewing; i<viewing+3; i++)
			{
				if(i<=buttons.size()-1)
				{
					pButton b = buttons.get(i);
					b.draw(g,cam);
				}
			}
			Up.draw(g,cam);
			Down.draw(g,cam);
		}
		else
		{
			for(pButton b : buttons)
			{
				b.draw(g,cam);
			}
		}

	}
	
	public ArrayList<pButton> getButtons()
	{
		return buttons;
	}
	public pButton getUpButton()
	{
		return Up;
	}
	public pButton getDownButton()
	{
		return Down;
	}

	public int getViewing() 
	{
		return viewing;
	}

	public void setViewing(int v) 
	{
		viewing = v;
	}

	public int getSelected() 
	{
		return Selected;
	}

	public void setSelected(int s)
	{
		if(s<=-1)
		{
			Selected = -1;
		}
		else
		{
			Selected = s;
		}
	}
	
	public void scrollUp()
	{
		if(viewing!=0)
		{
			viewing--;
			for(pButton b : buttons)
			{
				Rectangle rect = b.getBounds();
				rect.setY(rect.getY()-rect.height);
			}
		}
	}
	public void scrollDown()
	{
		if(viewing!=buttons.size()-3)
		{
			viewing++;
			for(pButton b : buttons)
			{
				Rectangle rect = b.getBounds();
				rect.setY(rect.getY()+rect.height);
			}
		}
	}
}
