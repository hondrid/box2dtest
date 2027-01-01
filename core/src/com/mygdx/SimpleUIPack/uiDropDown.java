package Main.ApothecaryGuide.SimpleUIPack;


import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiDropDownDef;

public class uiDropDown extends uiLabelPanel
{
	private uiButton Arrow;
	private boolean bordered = true, opened = false;
	private String label = "";
	private String[] options;
	private byte Selected = -1, count = 0;
	private float delta;
	
	public uiDropDown(Rectangle r, ArrayList<Object> data)
	{
		super(r, data);
		this.type = ui.DropDown;
		Arrow = new uiButton(0,0,VRect.getHeight(),VRect.getHeight(),"◀",true,data);
		if(VRect.getHeight()<=24)
		{
			Arrow.fontScale = 0.8f;
		}
		Arrow.setParent(this);
		add(Arrow);
	}
	
	/*
	public uiDropDown(float x, float y, float w, float h, String[] opt, boolean b, ArrayList<Object> data) 
	{
		super(x, y, w, h, b, data);
		this.type = ui.DropDown;
		options = opt;
		Arrow = new uiButton(VRect.getWidth()+12,12,VRect.getHeight(),VRect.getHeight(),"◀",true,data);
		if(VRect.getHeight()<=24)
		{
			Arrow.fontScale = 0.8f;
		}
		add(Arrow);
		int i = 0;
		count = (byte) options.length;
		for(String s : options)
		{
			i++;
			add(new uiButton(VRect.getWidth()/2,-32*i,VRect.getWidth(),VRect.getHeight(),s,false,data));
		}
		for(uiBase u : subs)
		{
			u.setType((byte) 4);
			u.parented = true;
		}
		Arrow.setType((byte) 4);
		Arrow.parented = true;
		label = options[0];
	}
	*/
	
	public void initOptions(String[] sa)
	{
		ArrayList<Object> data = new ArrayList<Object>();
		data.add(getMainApp());
		data.add(getCamera());
		data.add(getParentScreen());
		options = sa;
		count = 0;
		for(String s : sa)
		{
			uiButton tempButton = new uiButton(VRect.getWidth()/2,-32*count,VRect.getWidth(),VRect.getHeight(),s,false,data);
			tempButton.setParent(this);
			add(tempButton);
			count++;
		}
		label = options[0];	
	}
	
	@Override
	public void add(uiBase ele)
	{
		if(debug)
		{
			System.out.println(ele+" added to " + this+" on "+getParentScreen());
		}
		
		ele.VRect = new Rectangle( VRect.x+ele.VRect.x, VRect.y+ele.VRect.y, ele.VRect.width, ele.VRect.height);
		
		if(ele.type==ui.LabelPanel)
		{
			((uiLabelPanel)ele).rewrap();
		}
		
		subs.add(ele);
		ele.setParent(this);
	}
	
	public void updateSubs(Rectangle newRect)
	{
		Arrow.initVRect(new Rectangle(VRect.x+VRect.width+Arrow.VRect.width/2, VRect.y+Arrow.VRect.height/2, Arrow.VRect.width, Arrow.VRect.height));
		int i = 0;
		for(uiBase e : subs)
		{
			if(e!=Arrow)
			{
				e.initVRect(VRect.x+VRect.width/2-e.VRect.width/2, VRect.y-VRect.getHeight()*i-VRect.getHeight(), VRect.getWidth(), VRect.getHeight());
				i++;
			}
		}
	}
	
	public void addOptionFromString(String s)
	{
		ArrayList<Object> data = new ArrayList<Object>();
		data.add(getMainApp());
		data.add(getCamera());
		data.add(getParentScreen());
		add(new uiButton(VRect.getX()+5,VRect.getY()+(VRect.getHeight()-4)-(1+count)*32,VRect.getWidth()-42,32,s,true,data));
		subs.get(count).parented = true;
		count++;
	}
	
	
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
		Arrow.draw();
		font = g.getFont();
		if(bordered)
		{
			if(!clicked&&!hovering)
			{
				this.setRegion(regions.get(0));
				g.shape.setColor(uiColor);
			}
			else if(!clicked&&hovering)
			{
				this.setRegion(regions.get(1));
				g.shape.setColor(uiColor);
			}
			else if(clicked&&!hovering)
			{
				this.setRegion(regions.get(2));
				g.shape.setColor(uiColorD);
			}
			else if(clicked&&hovering)
			{
				this.setRegion(regions.get(2));
				g.shape.setColor(uiColorD);
			}
			
			g.shape.setProjectionMatrix(cam.combined);
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(2);
				g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
			g.shape.end();
			
			g.batch.begin();
				g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
				font.setColor(uiColor);
				font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-label.length()*6,(VRect.getY()+VRect.getHeight()/2)+10);
			g.batch.end();
		}
		else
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
				font.setColor(Color.WHITE);
				font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-label.length()*6,VRect.getY()+VRect.getHeight());
			g.batch.end();
		}
		for(uiBase b : subs)
		{
			if(b.getClicked())
			{
				Selected = (byte) subs.indexOf(b);
				if(Selected==0)
				{
					Arrow.setClicked(true);
				}
				else
				{
					label = ((uiButton)b).getLabel();
					opened = false;
				}
				
			}
		}
		if(clicked||Arrow.getClicked())
		{
			if(!opened)
			{
				opened = true;
				clicked = false;
				Arrow.setClicked(false);
			}
			else
			{
				opened = false;
				clicked = false;
				Arrow.setClicked(false);
			}
		}
		if(opened)
		{
			for(uiBase b : subs)
			{
				b.draw();
			}
		}
	}
	
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(button==Buttons.LEFT)
		{
			if(subs!=null)
			{
				for(uiBase uib : subs)
				{
					rb = uib.type.uiClass.cast(uib).uiClickCheck(x, y, ip, button);
					if(rb)
					{
						ip.addClickedElement(uib);
					}
				}
			}
			if(super.contains(x,y))
			{
				this.setClicked(true);
				rb = true;
			}
		}
		return rb;
	}
	
	
	public byte getSelected() 
	{
		return Selected;
	}

	public void setSelected(byte s) 
	{
		Selected = s;
	}
	
	public uiButton getArrow()
	{
		return Arrow;
	}

	public void setOpened(boolean b)
	{
		opened = b;
		
	}

	public void setLabel(String l)
	{
		label = l;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiDropDownDef d = (uiDropDownDef) def;
		uiDropDown e = this;
		if(d.opened||!d.opened)
		{
			e.setOpened(d.opened);
		}
		if(d.selected!=0)
		{
			e.setSelected(d.selected);
		}
		if(d.options.length!=0)
		{
			e.initOptions(d.options);
		}
	}
	
}
