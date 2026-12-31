package com.mygdx.game;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;

public class ScreenWorldGeneration extends ScreenBase
{
	final MainApp g;
	
	private OrthographicCamera camera;
	private static Texture img = new Texture("lolwtf.png");
	private static float[] vert = {0,0, 0,6480, 8640,6480, 8640,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	private static PolygonSprite mainSBS = new PolygonSprite(pr);
	
	private uiButton createB, backB;
	private uiTextField worldNameField = new uiTextField(1920/2,1080/2-166,172,32,"Enter Name",true);
	
	public ScreenWorldGeneration(final MainApp g)
	{
		this.g = g;
		
		camera = new OrthographicCamera();
		camera.setToOrtho(false,1920,1080);
		
		createB = new uiButton(1920/2,1080/2-200,128,32,"Create",true);
		backB = new uiButton(1920/2,1080/2-234,128,32,"Back",true);
		
		elements.add(createB);
		elements.add(backB);
		elements.add(worldNameField);
		
	}
	@Override
	public void show() 
	{
		// TODO Auto-generated method stub

	}

	@Override
	public void render(float delta) 
	{
		if(backB.getClicked())
		{
			worldNameField.reset();
			g.changeScreen(0);
		}
		if(createB.getClicked())
		{
			if(worldNameField.getLabel().equalsIgnoreCase("Enter Name"))
			{
				System.out.println("No name entered");
			}
			else
			{
				if(worldNameField.getLabel().length()!=0)
				{
					if(g.createWorldFolder(worldNameField.getLabel()))
					{
						g.createWorldFolder(worldNameField.getLabel());
						g.changeScreen(3);
						
					}
					else
					{
						System.out.println("World Exists");
					}
				}
			}
		}
		camera.update();
		ScreenUtils.clear(0, 0, 0, 1);

		g.batch.begin();
			g.batch.draw(mainSBS.getRegion(),0,0);
		g.batch.end();
		
		createB.draw(g,camera);
		backB.draw(g,camera);
		
		worldNameField.draw(g,camera);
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
		worldNameField.dispose();

	}
	
	@Override
	public void reset()
	{
		first = true;
		worldNameField.reset();
	}
	
	public uiTextField sendField()
	{
		return worldNameField;
	}
}
