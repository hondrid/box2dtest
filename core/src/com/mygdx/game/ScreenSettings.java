package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.ScreenUtils;

public class ScreenSettings extends ScreenBase
{
	final MainApp g;
	
	private OrthographicCamera cam;
	private uiTabbedPanel settingsPanel;
	private uiColorPicker uiColors;
	private uiButton back, selectUiColor;
	private uiNumberField fieldR, fieldG, fieldB;
	
	public ScreenSettings(final MainApp g)
	{
		this.g = g;
		
		cam = new OrthographicCamera();
		cam.setToOrtho(false,1920,1080);
		
		String[] options = {"Game","Video","Interface"};
		settingsPanel = new uiTabbedPanel(1920/2,1080/2,512,512,options);
		back = new uiButton(1920/2,1080/2-512,128,32,"Back",true);
		
		uiColors = new uiColorPicker(1920/2,1080/2);
		selectUiColor = (uiButton) uiColors.getSubs().get(0);
		
		settingsPanel.addElementToTab(uiColors, 2);
		
		elements.add(back);
		elements.add(settingsPanel);
		elements.addAll(settingsPanel.getSubs());
		for(ArrayList<uiBase> l : settingsPanel.getSubsubs())
		{
			elements.addAll(l);
		}
	}
	@Override
	public void show() 
	{
		// TODO Auto-generated method stub

	}

	@Override
	public void render(float delta) 
	{
		// TODO Auto-generated method stub
		cam.update();
		ScreenUtils.clear(0, 0, 0, 1);
		
		settingsPanel.draw(g, cam);

		if(back.getClicked())
		{
			g.changeScreen(0);
		}
		if(selectUiColor.getClicked())
		{
			g.setUiColor(uiColors.getColor());
		}
		back.draw(g,cam);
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
	public	ArrayList<uiBase> sendPanels() 
	{
		// TODO Auto-generated method stub
		return elements;
	}

}
