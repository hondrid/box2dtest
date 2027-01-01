package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.uiTextField;

public class ScreenWorldGeneration extends ScreenBase
{

	private final MainApp g;
	private uiTextField worldNameField;
	
	public ScreenWorldGeneration(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
	}
	
	@Override
	protected void onBuilt()
	{
		worldNameField = find("worldName");
	}

	public void createWorld()
	{
		if(!worldNameField.isSet() || worldNameField.getLabel().trim().length()==0)
		{
			System.out.println("No name entered");
		}
		else if(g.createWorldFolder(worldNameField.getLabel()))
		{
			g.changeScreen("Game");
		}
		else
		{
			System.out.println("World Exists");
		}
	}

	@Override
	public void render(float delta) 
	{
		ScreenUtils.clear(0, 0, 0, 1);
		g.batch.setProjectionMatrix(getCamera().combined);
		g.batch.begin();
			Backdrop.draw(g.batch);
		g.batch.end();
		super.render(delta);
	}

	@Override
	public void dispose() 
	{
	}
}
