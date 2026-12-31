package com.mygdx.game.oldUI;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.mygdx.game.MainApp;

public class pDropDown extends pButton
{
	private static TextureAtlas atlas = new TextureAtlas("ButtonBase.atlas");//0 - default, 1 - hover, 2 - clicked.
	private Array<PolygonRegion> regions = new Array<PolygonRegion>(3);
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static Texture imgBase = new Texture("ButtonBase.png");
	private static TextureRegion tr = new TextureRegion(imgBase);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	
	private Rectangle VRect;
	private pButton selection, Arrow;
	private ArrayList<pButton> buttons = new ArrayList<pButton>();
	private BitmapFont font;
	private int Selected = -1, count = 0;
	
	public pDropDown()
	{
		super();
		initField();
	}
	public pDropDown(float x, float y, float w, float h, String[] options)
	{
		super(x,y,w,h,"");
		VRect = new Rectangle(x,y,w,h);
		initField();
		Arrow = new pButton(VRect.getX(),VRect.getY(),32,32,"◀",true);
		selection = new pButton(VRect.getX(),VRect.getY(),VRect.getWidth()-32,VRect.getHeight(),"",true);
		for(String s : options)
		{
			buttons.add(new pButton(VRect.getX(),VRect.getY(),VRect.getWidth()-32,VRect.getHeight(),s));
		}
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
		
		//buttons.add(Up);
		//buttons.add(Down);
	}
	public void draw(MainApp g, OrthographicCamera cam)
	{
		font = g.getFont();
		Arrow.draw(g, cam);
		selection.draw(g, cam);
		
		if(Arrow.getClicked()||selection.getClicked())
		{
			for(pButton b : buttons)
			{
				b.draw(g,cam);
			}
		}
		for(pButton b : buttons)
		{
			if(b.getClicked())
			{
				Selected = buttons.indexOf(b);
				selection.setLabel(b.getLabel());
			}
		}
	}
}
