package com.mygdx.game;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

public class uiDropDown extends uiPanel
{
	private uiButton Arrow;
	private boolean bordered = false;
	private String label = "";
	private byte Selected = -1, count = 0;
	private Color darkCyan = new Color(0f,0.5f,0.5f,1f);
	
	public uiDropDown(float x, float y, float w, float h, String[] options, boolean b) 
	{
		super(x, y, w, h);
		this.type = 5;
		Arrow = new uiButton(VRect.getX()+VRect.getWidth(),VRect.getY(),32,32,"◀",true);
		int i = 0;
		count = (byte) options.length;
		for(String s : options)
		{
			i++;
			subs.add(new uiButton(VRect.getX(),VRect.getY()-32*i,VRect.getWidth()-32,VRect.getHeight(),s,false));
		}
		for(uiBase u : subs)
		{
			u.setType((byte) 4);
			u.setParented();
		}
		Arrow.setType((byte) 4);
		Arrow.setParented();
	}
	
	public void addOptionFromString(String s)
	{
		subs.add(new uiButton(VRect.getX()+5,VRect.getY()+(VRect.getHeight()-4)-(1+count)*32,VRect.getWidth()-42,32,s,true));
		subs.get(count).setParented();
		count++;
	}
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
		Arrow.draw(g,cam);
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
				g.shape.setColor(uiColor.mul(0.5f,0.5f,0.5f,1f));
			}
			else if(clicked&&hovering)
			{
				this.setRegion(regions.get(2));
				g.shape.setColor(uiColor.mul(0.5f,0.5f,0.5f,1f));
			}
			
			g.shape.setProjectionMatrix(cam.combined);
			g.shape.begin(ShapeType.Line);
				Gdx.gl.glLineWidth(2);
				g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth(),VRect.getHeight());
			g.shape.end();
			
			g.batch.begin();
				g.batch.draw(getRegion(),VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
				font.setColor(Color.CYAN);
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
				font.draw(g.batch,label,(VRect.getX()+VRect.getWidth()/2)-label.length()*6,(VRect.getY()+VRect.getHeight()/2)+10);
			g.batch.end();
		}
		for(uiBase b : subs)
		{
			if(b.getClicked())
			{
				label = ((uiButton)b).getLabel();
				Selected = (byte) subs.indexOf(b);
			}
		}
		if(clicked||Arrow.getClicked())
		{
			for(uiBase b : subs)
			{
				b.draw(g,cam);
			}
		}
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
	
}
