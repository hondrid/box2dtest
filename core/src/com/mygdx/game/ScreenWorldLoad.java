package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class ScreenWorldLoad extends ScreenBase
{
	final MainApp g;
	
	private static Texture img = new Texture("lolwtf.png");
	private static float[] vert = {0,0, 0,6480, 8640,6480, 8640,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	private static PolygonSprite mainSBS = new PolygonSprite(pr);
	
	private OrthographicCamera camera;
	
	private uiButton loadB, backB, createB;
	private uiScrollPanel worldsSelect;
	private uiLabelPanel selected;

	private ArrayList<String> worlds = new ArrayList<String>();
	
	public ScreenWorldLoad(final MainApp g)
	{
		this.g = g;
		
		camera = new OrthographicCamera();
		camera.setToOrtho(false,1920,1080);
		
		worldsSelect = new uiScrollPanel(1920/2,1080/2,256,128);
		
		loadB = worldsSelect.createButtonFromString("load");
		createB = worldsSelect.createButtonFromString("create");
		backB = new uiButton(1920/2+64,1080/2-128,64,32,"Back",true);
		selected = new uiLabelPanel(1920/2-32,1080/2-128,128,32,"");
		
		
		elements.add(selected);
		elements.add(backB);
		elements.add(loadB);
		elements.add(createB);
		
		elements.add(worldsSelect);
		elements.add(worldsSelect.getUpButton());
		elements.add(worldsSelect.getDownButton());
	}
	@Override
	public void show() 
	{
		// TODO Auto-generated method stub

	}

	@Override
	public void render(float delta) 
	{
		if(first)
		{
			worldsSelect.clear();
			worlds = g.getWorldNames();
			for(String s : worlds)
			{
				worldsSelect.createButtonFromString(s);
			}
			elements.addAll(worldsSelect.getSubs());
			first = false;
		}
		if(backB.getClicked())
		{
			g.changeScreen(0);
		}
		if(createB.getClicked())
		{
			g.changeScreen(1);
		}
		if(worldsSelect.getSelected()!=-1)
		{
			if(loadB.getClicked())
			{
				g.setCurrentWorld(worldsSelect.getSelected());
				g.changeScreen(3);
			}
			selected.setLabel(g.getWorldNames().get(worldsSelect.getSelected()));
		}
		else
		{
			selected.setLabel("");
		}
		
		
		camera.update();
		
		g.batch.begin();
			g.batch.draw(mainSBS.getRegion(),0,0);
		g.batch.end();
		
		loadB.draw(g,camera);
		backB.draw(g,camera);
		createB.draw(g,camera);
		
		worldsSelect.draw(g,camera);
		selected.draw(g,camera);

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
		// TODO Auto-generated method stub

	}
	
	@Override
	public void reset()
	{
		first = true;
		worldsSelect.reset();
	}
	
}
