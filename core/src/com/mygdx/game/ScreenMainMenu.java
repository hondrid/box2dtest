package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.uiButton;
import com.mygdx.SimpleUIPack.uiPanel;

import java.util.ArrayList;

public class ScreenMainMenu extends ScreenBase
{
	final MainApp g;
	
	private static Texture img = new Texture("lolwtf.png");
	private static float[] vert = {0,0, 0,6480, 8640,6480, 8640,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	private static PolygonSprite mainSBS = new PolygonSprite(pr);

	private OrthographicCamera camera;
	private uiButton startB, settingsB, exitB, builderB;
	private uiPanel startPanel;
	private GlyphLayout title, title2;
	BitmapFont f;
	
	public ScreenMainMenu(final MainApp g)
	{
		this.g = g;
		f = g.getTitleFont();
		f.getData().setScale(3f);
		title = new GlyphLayout(g.getTitleFont(), "Rogue Space");
		title2 = new GlyphLayout(g.getTitleFont(), "Fortress");
		camera = new OrthographicCamera();
		camera.setToOrtho(false,1920,1080);
		
		startPanel = new uiPanel(rwidth2,rheight2,128,32);
		startB = new uiButton(rwidth2,rheight2,128,32,"",true);
		
		settingsB = new uiButton(rwidth2,rheight2-32,128,32,"Settings",true);
		exitB = new uiButton(rwidth2,rheight2-64,128,32,"Exit!",true);
		builderB = new uiButton(rwidth2,rheight2-96,128,32,"Editor",true);
		startPanel.add(startB);
		startPanel.add(settingsB);
		startPanel.add(exitB);
		startPanel.add(builderB);
		
		elements.add(startPanel);
		elements.addAll(startPanel.getSubs());
	}

	@Override
	public void show() 
	{
		//TextButton Start = new TextButton("Start", null);
	}

	@Override
	public void render(float delta) 
	{
		if(g.getWorldsExist())
		{
			startB.setLabel("Start");
		}
		else
		{
			startB.setLabel("New Game");
		}
		if(startB.getClicked())
		{
			//Start - 0, Generation - 1, Load - 2, Game - 3, Settings - 4, Test - 5;
			if(startB.getLabel().equalsIgnoreCase("new game"))
			{
				g.changeScreen(1);
			}
			else
			{
				g.changeScreen(2);
			}
		}
		if(settingsB.getClicked())
		{
			g.changeScreen(4);
		}
		if(exitB.getClicked())
		{
			Gdx.app.exit();
		}
		if(builderB.getClicked())
		{
			g.changeScreen(5);
		}
		camera.update();
		ScreenUtils.clear(0, 0, 0, 1);
		
		drawTitle();
		
		startPanel.draw(g,camera);
		
	}
	private void drawTitle() 
	{
		g.batch.begin();
			float off1 = title.width, off2 = title2.width;
			g.batch.draw(mainSBS.getRegion(),0,0);
			f.setColor(Color.WHITE);
			f.draw(g.batch,title,rwidth2-off1/2,rheight*3/4);
			f.draw(g.batch,title2,rwidth2-off2/2,rheight*3/4-title.height*1.3f);
		g.batch.end();	
	}

	@Override
	public void resize(int width, int height) 
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void pause() 
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void resume() 
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void hide() 
	{
		// TODO Auto-generated method stub
		
	}

	@Override
	public void dispose() 
	{
		img.dispose();
		for(uiBase b : elements)
		{
			b.dispose();
		}
		
	}
}
