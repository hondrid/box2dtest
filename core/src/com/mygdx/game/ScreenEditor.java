package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.ScreenUtils;

/*
 * Ideas for ship creation.
 * -Layer system 
 * 
 */
public class ScreenEditor extends ScreenBase 
{
	final MainApp g;
	private OrthographicCamera camera;
	private uiDrawPanel drawPanel;
	private uiButton backButton, exportButton;
	private int editorMode = 0;

	public ScreenEditor(final MainApp g)
	{
		this.g = g;
		camera = new OrthographicCamera();
		camera.setToOrtho(false,1920,1080);
		drawPanel = new uiDrawPanel(1920/2,1080/2);
		backButton = new uiButton(1920/2,60,64,24,"Back",true);
		exportButton = new uiButton(1920/2,80,64,24,"Export",true);
		
		elements.add(backButton);
		elements.add(exportButton);
		drawPanel.addToArray(elements);
	}
	
	@Override
	public void show() 
	{
		// TODO Auto-generated method stub
		drawPanel.redraw();
	}

	@Override
	public void render(float delta)
	{
		camera.update();
		ScreenUtils.clear(0, 0, 0, 1);
		if(backButton.clicked)
		{
			g.changeScreen(0);
		}
		
		if(editorMode==0)
		{
			drawPanel.setDrawable(true);
		}
		else if(editorMode==1)
		{
			drawPanel.setDrawable(false);
		}
		for(uiBase uib: elements)
		{
			uib.draw(g, camera);
		}
		
		
		g.batch.begin();
		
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
		// TODO Auto-generated method stub

	}
	
}
