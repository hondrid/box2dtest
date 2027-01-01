package com.mygdx.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

public class uiBase extends PolygonSprite implements UIRendering
{
	public enum uiState
	{
		Null,
		Hovering,
		Clicked;
	}
	static float[] vert = {0,0, 0,32, 32,32, 32,0};
	static short[] tris = {0,1,2,0,3,2};
	static Texture imgBase = new Texture("ButtonBase.png");
	static TextureRegion tr = new TextureRegion(imgBase);
	static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	
	static TextureAtlas atlas = new TextureAtlas("ButtonBase.atlas");
	Array<PolygonRegion> regions = new Array<PolygonRegion>(3);
	public ArrayList<uiBase> subs = new ArrayList<uiBase>();
	public Rectangle VRect = new Rectangle();
	
	public uiBase Parent;
	public Color uiColor, uiColorD, uiColorH; 
	public ui type = ui.Base;
	public uiState status;
	public boolean clicked = false, hovering = false, 
			parented = false, isParent = false, draggable = false, first = true, 
			HLocked = false, VLocked = false, toggable = false,
			focusable = false, debug, debugDraw, mouseDebug;
	protected boolean AppSet = false;
	
	public MainApp MA;
	private OrthographicCamera MainCam;
	private Screens ParentScreen;
	private String actionID;
	private ArrayList<Object> AppData;
	
	public static DynamicParser DP = new DynamicParser();
	public uiBaseDefinition def;
	public String id;
	
	public uiBase() 
	{
		super(pr);
		initVRect(16,16,32,32);
	}
	
	public uiBase(ArrayList<Object> data) 
	{
		super(pr);
		if(!AppSet)
		{
			MA = (MainApp) data.get(0);
			MainCam = (OrthographicCamera) data.get(1);
			ParentScreen = (Screens) data.get(2);
			setAppData(data);
			AppSet = true;
			uiColor = MA.uiColor;
			uiColorD = uiColor.cpy().mul(0.5f,0.5f,0.5f,1f);
			uiColorH = uiColor.cpy().mul(0.75f,0.75f,0.75f,1f);
			debug = MA.debug;
			debugDraw = MA.debugDraw;
			mouseDebug = MA.mouseDebug;
			if(debug){System.out.println("Ui Init "+this);}
		}
	}
	
	public uiBase(Rectangle rect, ArrayList<Object> data)
	{
		super(pr);
		if(!AppSet)
		{
			MA = (MainApp) data.get(0);
			MainCam = (OrthographicCamera) data.get(1);
			ParentScreen = (Screens) data.get(2);
			setAppData(data);
			AppSet = true;
			uiColor = MA.uiColor;
			uiColorD = uiColor.cpy().mul(0.5f,0.5f,0.5f,1f);
			uiColorH = uiColor.cpy().mul(0.75f,0.75f,0.75f,1f);
			debug = MA.debug;
			debugDraw = MA.debugDraw;
			if(debug){System.out.println("Ui Init "+this);}
		}
		initVRect(rect);
	}
	

	public void initVRect(Rectangle rect)
	{
		VRect.set(rect);
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		this.setX(VRect.getX());
		this.setY(VRect.getY());
		this.setRegion(regions.get(0));
	}

	public void initVRect(float x, float y, float w, float h)
	{
		VRect.set(new Rectangle(x,y,w,h));
		for(TextureRegion r : atlas.getRegions())
		{
			regions.add(new PolygonRegion(r,vert,tris));
		}
		this.setX(VRect.getX());
		this.setY(VRect.getY());
		this.setRegion(regions.get(0));
	}
	
	public void updateZoom()
	{
		Rectangle oldRect = new Rectangle(VRect);
		if(MainCam.zoom<1f)
		{
			oldRect.width = oldRect.width*(1+(1-MainCam.zoom));
			oldRect.height = oldRect.height*(1+(1-MainCam.zoom));
		}
		//System.out.println(VRect+", "+oldRect);
		VRect.set(oldRect);
	}
	
	@Override
	public void draw()
	{
		if(focusable)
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
		}
		else
		{
			this.setRegion(regions.get(0));
		}
		MA.batch.begin();
			MA.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
		MA.batch.end();
		
		for(uiBase b : subs)
		{
			b.type.uiClass.cast(b).draw();
		}
	}
	
	public boolean contains(float x, float y)
	{
		hovering = VRect.contains(x, y);
		if(hovering)
		{
			if(subs.size()!=0)
			{
				for(uiBase b : subs)
				{
					b.contains(x, y);
				}
			}
			if(mouseDebug)
			{
				System.out.print("Mouse hovering on " + this);
				if(this.type==ui.Button)
				{
					System.out.print(", "+uiButton.class.cast(this).label+" on Screen"+this.getParentScreen().type);
				}
				System.out.print("\n");
			}
		}
		return hovering;
	}
	
	public void setType(byte i)
	{
		for(ui v : ui.values())
		{
			if(v.num==i)
			{
				type = v;
			}
		}
	}
	
	public ui getType()
	{
		return type;
	}
	
	public void unparent()
	{
		parented = false;
		Parent = this;
	}
	
	public void setParented(boolean b)
	{
		parented = true;
	}
	
	public boolean isParented()
	{
		return (Parent!=null) ? true : false;
	}
	

	public void setIsParent(boolean b) 
	{
		this.isParent = b;
	}

	public void setParent(uiBase b)
	{
		if(b!=null)
		{
			Parent = b;
			parented = true;
			//System.out.println(this+" parented to "+b);
		}
	}
	
	public uiBase getParent()
	{
		return Parent;
	}
	
	public void add(uiBase ele)
	{
		isParent = true;
		float x = ele.VRect.x, y = ele.VRect.y, w = ele.VRect.width, h = ele.VRect.height;

		// Strings in the layout are relative to this element; otherwise the rect is already an offset.
		if(ele.def!=null && ele.def.VRect!=null && ele.def.VRect.xs!=null)
		{
			w = DP.parseString(ele.def.VRect.ws, 0, 0, VRect.width, VRect.height);
			h = DP.parseString(ele.def.VRect.hs, 0, 0, VRect.width, VRect.height);
			x = DP.parseString(ele.def.VRect.xs, w, h, VRect.width, VRect.height);
			y = DP.parseString(ele.def.VRect.ys, w, h, VRect.width, VRect.height);
		}

		ele.translate(VRect.x + x - ele.VRect.x, VRect.y + y - ele.VRect.y);
		ele.VRect.setSize(w, h);
		if(ele instanceof uiLabelPanel)
		{
			((uiLabelPanel)ele).rewrap();
		}
		ele.setParent(this);
		subs.add(ele);

		if(debug)
		{
			System.out.println(ele+" added to " + this+" on "+ParentScreen.type);
		}
	}

	/** Moves this element and everything inside it. */
	public void translate(float dx, float dy)
	{
		VRect.x += dx;
		VRect.y += dy;
		for(uiBase b : subs)
		{
			b.translate(dx, dy);
		}
	}

	public void updateSubs()
	{
	}

	public void updateSubs(Rectangle r)
	{
	}

	public void remove(uiBase ele)
	{
		if(subs.contains(ele))
		{
			subs.remove(ele);
		}
	}

	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int c)
	{
		if(contains(x,y)&&focusable&&c==Buttons.LEFT)
		{
			setClicked(true);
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
					}
					else
					{
						b.setClicked(false);
					}
				}
			}
			return true;
		}
		else
		{
			setClicked(false);
			if(subs.size()!=0)
			{
				for(uiBase b : subs)
				{
					if(b.contains(x, y))
					{
						b.setClicked(false);
					}
				}
			}
			return false;
		}
	}
	
	public boolean getFocusable()
	{
		return focusable;
	}
	
	public void setFocusable(boolean b)
	{
		focusable = b;
	}
	
	public void setClicked(boolean b)
	{
		clicked = b;
		if(clicked&&actionID!=null)
		{
			setRegion(regions.get(2));
			MA.triggerAction(actionID);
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
			VRect.setPosition(x-VRect.getWidth(), y-VRect.getHeight());
		}
		else if(!HLocked&&VLocked)
		{
			VRect.setPosition(x-VRect.getWidth(), VRect.y);
		}
		else if(HLocked&&!VLocked)
		{
			VRect.setPosition(VRect.x, y-VRect.getHeight());
		}
		else
		{
			VRect.setPosition(VRect.x, VRect.y);
		}
	}
	public boolean move(float x, float y, Rectangle moveBounds)
	{
		if(!HLocked&&!VLocked)
		{
			if(moveBounds.contains(x,y))
			{
				VRect.setPosition(x, y);
			}
		}
		else if(!HLocked&&VLocked)
		{
			VRect.setPosition(x-VRect.getWidth(), VRect.y);
		}
		else if(HLocked&&!VLocked)
		{
			VRect.setPosition(VRect.x, y-VRect.getHeight());
		}
		else
		{
			VRect.setPosition(VRect.x, VRect.y);
		}
		return true;
	}

	public void setPosition(float x, float y)
	{
		VRect.setPosition(x, y);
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
	
	public ArrayList<uiBase> getSubs()
	{
		return subs;
	}
	
	public boolean hasSubs()
	{
		if(subs.size()!=0)
		{
			return true;
		}
		else
		{
			return false;
		}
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
		uiColorD = c.cpy().mul(0.5f,0.5f,0.5f,1f);
		uiColorH = c.cpy().mul(0.75f,0.75f,0.75f,1f);
		for(uiBase b : subs)
		{
			b.setUiColor(c);
		}
	}
	
	public Object[] GetApp()
	{
		Object[] RA = new Object[2];
		if(AppSet)
		{
			RA[0] = MA;
			RA[1] = MainCam;
		}
		return RA;
	}
	
	public boolean IsAppSet()
	{
		return AppSet;
	}
	
	public void setMainApp(MainApp MA)
	{
		this.MA = MA;
		AppSet = true;
	}
	
	public MainApp getMainApp()
	{
		return MA;
	}
	
	public void setCamera(OrthographicCamera MC)
	{
		MainCam = MC;
		if(subs.size()!=0)
		{
			for(uiBase b : subs)
			{
				b.setCamera(MC);
			}
		}
		AppData.set(1, MC);
	}
	
	public OrthographicCamera getCamera()
	{
		return MainCam;
	}
	
	public void setParentScreen(Screens ps)
	{
		ParentScreen = ps;
	}
	
	public Screens getParentScreen()
	{
		return ParentScreen;
	}
	
	public void setAction(String id) 
	{
	    this.actionID = id;
	}

	public String getAction() 
	{
	    return actionID;
	}
	
	public ArrayList<Object> getAppData()
	{
		return AppData;
	}
	public void setAppData(ArrayList<Object> appData)
	{
		AppData = appData;
	}
	
	public void dispose()
	{
		atlas.dispose();
		imgBase.dispose();
	}

	public boolean unclick()
	{
		boolean rb = false;
		setClicked(false);
		
		if(hasSubs())
		{
			for(uiBase b : subs)
			{
				if(b.clicked)
				{
					System.out.println(" Subs unclicked: "+b);
					rb = b.unclick();
					setClicked(rb);
				}
			}
		}
		return rb;
	}

	public void configure(uiBaseDefinition def) 
	{
		this.def = def;
		this.setFocusable(def.focusable);
		this.setDraggable(def.draggable);
		this.setToggable(def.toggable);
		this.setType((byte) ui.getValueByStr(def.type));
		if(def.Color!=null)
		{
			this.setUiColor(DP.parseColorFromHex(def.Color));
		}
		
		configureSubs(def);
	}
	
	public void configureSubs(uiBaseDefinition def)
	{
		if (def.subs != null)
		{
			for (uiBaseDefinition subDef : def.subs)
			{
				uiBase child = uiBuilder.buildUI(subDef, AppData);
				child.def = subDef;
				//child.setParent(element);
				this.add(child);
			}
		}
	}

}
