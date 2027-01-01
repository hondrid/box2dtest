package com.mygdx.SimpleUIPack;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiTabDef;
import com.mygdx.SimpleUIPack.JSONDefinitions.uiTabbedPanelDef;

public class uiTabbedPanel extends uiPanel
{
	/* Name should be straight forward, but idea is make a panel that is bordered and
	 * at the top of that panel are buttons for options.
	 * 
	 */
	private int Selected, tabcount;
	private ArrayList<String> options;
	public HashMap<String, ArrayList<uiBase>> subsubs = new HashMap<String, ArrayList<uiBase>>();
	
	/*unused
	public uiTabbedPanel(float x, float y, float w, float h, String [] options)
	{
		super(x,y,w,h);
		this.type = 7;
		this.setBordered(true);
		count = 0;
		for(String s : options)
		{
			
			this.addButton(64+count*132,VRect.getHeight()+12,128,24,s,true);
			subsubs.add(new ArrayList<uiBase>());
			count++;
			if(count>options.length-1)
			{
				break;
			}
		}
		count = options.length;
	}
	*/
	public uiTabbedPanel(Rectangle r, ArrayList<Object> data)
	{
		super(r,data);
		
	}
	/*
	public uiTabbedPanel(int x, int y, int w, int h, String[] options, ArrayList<Object> data)
	{
		super(x,y,w,h,data);
		this.type = ui.TabbedPanel;
		this.setBordered(true);
		this.setFocusable(false);
		tabcount = 0;
		for(String s : options)
		{
			add(new uiButton(64+tabcount*132,VRect.height+12,128,24,s,true,data));
			subsubs.put(s,new ArrayList<uiBase>());
			tabcount++;
			if(tabcount>options.length-1)
			{
				break;
			}
		}
		tabcount = options.length;
		setParentScreen((Screens) data.get(2));
	}*/
	
	public void addTabs(ArrayList<String> tabs)
	{
		ArrayList<Object> data = super.getAppData();
		tabcount = 0;
		options = tabs;
		for(String s : options)
		{
			add(new uiButton(VRect.width/2-options.size()/2*132+tabcount*132-64,VRect.height+12,128,24,s,true,data));
			subsubs.put(s,new ArrayList<uiBase>());
			tabcount++;
		}
	}
	
	// I think I need a dynamic updateSubs method that is overrided in every single ui element...
	public void addElementToTab(uiBase ele, String tab)
	{
		subsubs.get(tab).add(ele);
		// The element's rect is relative to this panel.
		ele.translate(VRect.x, VRect.y);
		ele.setParent(this);
		if(getMainApp().debug)
		{
			System.out.println(ele + " added to " + this + " on tab " + tab);
		}
	}
	
	/*old method
	public void addElementToTab(uiBase ele, int index)
	{
		if(getMainApp().debug)
		{
			System.out.println(ele + " added to " + this + " on tab " + options.get(index));
		}
		if(ele.getSubs().size()!=0)
		{
			for(uiBase subele : ele.getSubs())
			{
				subele.VRect = new Rectangle(this.VRect.x+subele.VRect.x+this.VRect.width/2,this.VRect.y+this.VRect.height/2+subele.VRect.y,subele.VRect.width,subele.VRect.height);
				subsubs.get(index).add(subele);
			}
		}
		subsubs.get(index).add(ele);
		ele.VRect = new Rectangle(this.VRect.x+ele.VRect.x+this.VRect.width/2,this.VRect.y+this.VRect.height/2+ele.VRect.y,ele.VRect.width,ele.VRect.height);
		if(ele.type==ui.Slider)
		{
			((uiSlider) ele).initMoveBounds(ele.VRect.x,ele.VRect.y);
		}
		ele.setParent(this);
	}
	*/
	@Override
	public void draw()
	{
		MainApp g;
		OrthographicCamera cam;
		if(Parent!=null)
		{
			g = (MainApp) Parent.GetApp()[0];
			cam = (OrthographicCamera) Parent.GetApp()[1];
			uiColor = Parent.getUiColor();
		}
		else
		{
			g = getMainApp();
			cam = getCamera();
			uiColor = getUiColor();
		}
		
		if(bordered)
		{
			g.shape.setProjectionMatrix(cam.combined);
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(1);
				g.shape.setColor(uiColor);
				g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
			g.shape.end();
		}
		else
		{
			
		}
		
		for(uiBase b : subs)
		{
			b.type.uiClass.cast(b).draw();
			if(b.getClicked())
			{
				String bLabel = ((uiButton)b).getLabel();
				for(int i = 0; i<options.size(); i++)
				{
					if(options.get(i)==bLabel)
					{
						setSelected(i);
					}
				}
			}
		}
		
		for(uiBase sb : subsubs.get(options.get(Selected)))
		{
			sb.type.uiClass.cast(sb).draw();
		}
		//super.draw();
	}
	@Override
	public boolean contains(float x, float y)
	{
		boolean rb = false;
		for(uiBase s : subs)
		{
			if(s.contains(x, y))
			{
					rb = true;
					s.setHovering(true);
			}
			else
			{
					rb = false;
					s.setHovering(false);
			}
		}
		for(uiBase sb : subsubs.get(options.get(Selected)))
		{
			if(sb.contains(x, y))
			{
					rb = true;
					sb.setHovering(true);
			}
			else
			{
					rb = false;
					sb.setHovering(false);
			}
		}
		if(super.contains(x,y))
		{
			rb = true;
		}
		return rb;
	}
	
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(button==Buttons.LEFT)
		{
			for(uiBase s : subs)
			{
				rb = s.type.uiClass.cast(s).uiClickCheck(x, y, ip, button);
				if(rb)
				{
					setSelected(subs.indexOf(s));
					if(!ip.clickedContains(s))
					{
						ip.addClickedElement(s);
					}
				}
			}
		}
		for(uiBase sb : subsubs.get(options.get(Selected)))
		{
			if(sb.focusable)
			{
				rb = sb.type.uiClass.cast(sb).uiClickCheck(x, y, ip, button);
				if(rb)
				{
					if(debug)
					{
						System.out.println("Click: trace, "+sb+" inside "+this+" on "+this.getParentScreen()+" focusable? "+sb.focusable+"(Printed."+this+")");
						if(sb.type==ui.Button)
						{
							System.out.println("\t"+uiButton.class.cast(sb).label);
						}
					}
					if(!ip.clickedContains(sb))
					{
						ip.addClickedElement(sb);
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
	
	@Override
	public void add(uiBase ele)
	{
		if(debug)
		{
			System.out.println(ele+" added to " + this+" on "+getParentScreen());
		}
		
		ele.translate(VRect.x, VRect.y);
		subs.add(ele);
		ele.setParent(this);
	}
	
	@Override
	public void translate(float dx, float dy)
	{
		super.translate(dx, dy);
		for(ArrayList<uiBase> tab : subsubs.values())
		{
			for(uiBase b : tab)
			{
				b.translate(dx, dy);
			}
		}
	}
	
	@Override
	public void setUiColor(com.badlogic.gdx.graphics.Color c)
	{
		super.setUiColor(c);
		for(ArrayList<uiBase> tab : subsubs.values())
		{
			for(uiBase b : tab)
			{
				b.setUiColor(c);
			}
		}
	}
	
	public HashMap<String,ArrayList<uiBase>> getSubsubs()
	{
		return subsubs;
	}
	
	public ArrayList<uiBase> getDrawnSubs()
	{
		return subsubs.get(options.get(Selected));
	}
	
	public int getSelected()
	{
		return Selected;
	}

	public void setSelected(int selected)
	{
		Selected = selected;
	}
	
	public void setOptions(ArrayList<String> o)
	{
		options = o;
	}
	public ArrayList<String> getOptions()
	{
		return options;
	}
	@Override
	public boolean unclick()
	{
		boolean rb = true;
		for(String opt : options)
		{
			ArrayList<uiBase> ssbs = subsubs.get(opt);
			for(uiBase ssb : ssbs)
			{
				rb = ssb.unclick();
				setClicked(rb);
			}
		}
		return rb;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiTabbedPanelDef d = (uiTabbedPanelDef) def;
		uiTabbedPanel e = this;
		e.setBordered(d.bordered);
		if(d.Selected!=0)
		{
			e.setSelected(d.Selected);
		}
		
		if(d.options!=null)
		{
			e.addTabs(d.options);
		}
		
		if (d.subsubs != null)
		{
			for (uiTabDef tabDef : d.subsubs)
			{
				for(uiBaseDefinition subsubDef : tabDef.tabsubs)
				{
					uiBase child = uiBuilder.buildUI(subsubDef, this.getAppData());
					e.addElementToTab(child,tabDef.tab);
					
				}
			}
		}
	}
}

