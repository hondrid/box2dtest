package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

public class uiTabbedPanel extends uiPanel
{
	/* Name should be straight forward, but idea is make a panel that is bordered and
	 * at the top of that panel are buttons for options.
	 * 
	 */
	private int Selected, count;
	
	public ArrayList<ArrayList<uiBase>> subsubs = new ArrayList<ArrayList<uiBase>>();
	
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
	
	public void addElementToTab(uiBase ele, int index)
	{
		if(ele.type==0||ele.type==7||ele.type==10)
		{
			subsubs.get(index).addAll(((uiPanel)ele).getSubs());
		}
		subsubs.get(index).add(ele);
	}
	@Override
	public void draw(MainApp g, OrthographicCamera cam)
	{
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
			b.draw(g,cam);
			if(b.getClicked())
			{
				Selected = subs.indexOf(b);
			}
		}
		for(uiBase sb : subsubs.get(Selected))
		{
			sb.draw(g,cam);
		}
		
	}
	
	public ArrayList<ArrayList<uiBase>> getSubsubs()
	{
		return subsubs;
	}

}
