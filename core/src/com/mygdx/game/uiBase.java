package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class uiBase extends PolygonSprite
{
	private static TextureAtlas atlas = new TextureAtlas("ButtonBase.atlas");//0
	public Array<PolygonRegion> regions = new Array<PolygonRegion>(4);
	
	public ArrayList<uiBase> subs = new ArrayList<uiBase>();
	
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static Texture imgBase = new Texture("ButtonBase.png");
	private static TextureRegion tr = new TextureRegion(imgBase);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	
	float[] HSV = new float[3];
	public Color uiColor = Color.CYAN, uiColorD = uiColor.cpy().mul(0.5f,0.5f,0.5f,1f); 
	
	public Rectangle VRect;
	public byte type = -1;
	public boolean clicked = false, hovering = false, 
			parented = false, draggable = false, first = true, 
			HLocked = false, VLocked = false, toggable = false;
	private boolean debug = false;
	
	
	
	public uiBase() 
	{
		super(pr);
		init();
	}
	
	public uiBase(float x, float y, float w, float h)
	{
		super(pr);
		VRect = new Rectangle(x-w/2,y-h/2,w,h);
		init();
	}
	
	public void init()
	{
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		this.setX(VRect.getX());
		this.setY(VRect.getY());
		this.setRegion(regions.get(0));
	}
	
	public void draw(MainApp g, OrthographicCamera cam)
	{
		if(!clicked&&!hovering)
		{
			this.setRegion(regions.get(0));
		}
		else if(!clicked&&hovering)
		{
			this.setRegion(regions.get(1));
		}
		else if(clicked&&!hovering)
		{
			this.setRegion(regions.get(2));
		}
		else if(clicked&&hovering)
		{
			this.setRegion(regions.get(2));
		}
		
		g.batch.begin();
			g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
		g.batch.end();
		
		for(uiBase b : subs)
		{
			b.draw(g,cam);
		}
	}
	
	public boolean contains(float x, float y)
	{
		return VRect.contains(x, y);
	}
	
	public void setType(byte i)
	{
		type = i;
	}
	
	public byte getType()
	{
		return type;
	}
	
	public void unparent()
	{
		parented = false;
	}
	
	public void setParented()
	{
		parented = true;
	}
	
	public boolean getParented()
	{
		return parented;
	}
	
	public void setClicked(boolean b)
	{
		clicked = b;
		if(clicked)
		{
			setRegion(regions.get(2));
		}
		else
		{
			setRegion(regions.get(0));
		}
	}
	
	public boolean getClicked()
	{
		if(!toggable)
		{
			if(clicked)
			{
				clicked = false;
				return true;
			}
			else
			{
				return clicked;
			}
		}
		else
		{
			return clicked;
		}
	}
	
	public void setHovering(boolean b)
	{
		hovering = b;
		if(hovering)
		{
			setRegion(regions.get(1));
		}
		else
		{
			setRegion(regions.get(0));
		}
	}
	
	public boolean getHovering()
	{
		return hovering;
	}
	
	public void setDraggable(boolean b) 
	{
		draggable = b;
	}
	
	public boolean getDraggable() 
	{
		return draggable;
	}
	
	public void setToggable(boolean b)
	{
		toggable = b;
	}
	
	public boolean getToggable()
	{
		return toggable;
	}
	
	public void horizontalLock(boolean b)
	{
		HLocked = b;
	}
	
	public void verticalLock(boolean b)
	{
		VLocked = b;
	}
	
	public void axisLock(boolean x, boolean y)
	{
		HLocked = x;
		VLocked = y;
	}
	
	public void move(float x, float y)
	{
		if(!HLocked&&!VLocked)
		{
			VRect.setPosition(x-VRect.getWidth()/2, y-VRect.getHeight()/2);
		}
		else if(!HLocked&&VLocked)
		{
			VRect.setPosition(x-VRect.getWidth()/2, VRect.y);
		}
		else if(HLocked&&!VLocked)
		{
			VRect.setPosition(VRect.x, y-VRect.getHeight()/2);
		}
		else
		{
			VRect.setPosition(VRect.x, VRect.y);
		}
	}
	
	public void setPosition(float x, float y)
	{
		VRect.setPosition(x, y);
	}
	
	public void setVRect(Rectangle r)
	{
		VRect = new Rectangle(r);
	}
	
	public Rectangle getVRect()
	{
		return VRect;
	}
	
	public void setVerts(float [] v)
	{
		if(v.length!=vert.length)
		{
			System.out.println("verts arrray wrong size");
		}
		else
		{
			int i = 0;
			for(float f : v)
			{
				vert[i] = f;
			}
		}
	}
	
	public void add(uiBase ele)
	{
		if(debug )
		{
			System.out.println(ele+" added to " + this);
		}
		if(ele.subs.size()!=0)
		{
			subs.addAll(ele.subs);
		}
		subs.add(ele);
	}
	
	public void remove(uiBase ele)
	{
		if(subs.contains(ele))
		{
			subs.remove(ele);
		}
	}
	
	public ArrayList<uiBase> addToArray(ArrayList<uiBase> al)
	{
		ArrayList<uiBase> r = al;
		r.add(this);
		if(subs.size()!=0)
		{
			r.addAll(subs);
		}
		return r;
	}
	
	public boolean isParent()
	{
		return (subs.size()>0) ? true : false;
	}
	public ArrayList<uiBase> getSubs()
	{
		return subs;
	}
	
	public float[] getVerts()
	{
		return vert;
	}
	
	public void setTris(short[] s)
	{
		if(s.length!=vert.length)
		{
			System.out.println("Triangle arrray wrong size");
		}
		else
		{
			int i = 0;
			for(short s1 : s)
			{
				tris[i] = s1;
			}
		}
	}
	
	public short[] getTris()
	{
		return tris;
	}
	
	public Color getUiColor()
	{
		return uiColor;
	}
	
	public void setUiColor(Color c)
	{
		uiColor = c;
	}
	
	public void dispose()
	{
		atlas.dispose();
		imgBase.dispose();
	}
}
