package com.mygdx.game;

import java.util.BitSet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;

public class ScreenTest extends ScreenBase
{
	final MainApp g;
	
	private OrthographicCamera camera;
	
	
	private static Texture img = new Texture("lolwtf.png");
	private static float[] vert = {0,0, 0,6480, 8640,6480, 8640,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	private static PolygonSprite mainSBS = new PolygonSprite(pr);
	
	private TextureOverlay ov = new TextureOverlay();
	//PlayerShip shit = new PlayerShip();
	private float pMove = 0f, pTurn = 0f;
	
	private BitSet piss = new BitSet(10);
	
	private int i = -100;
	public ScreenTest(final MainApp g)
	{
		this.g = g;
		camera = new OrthographicCamera();
		camera.setToOrtho(false,1920,1080);
		
		for(int i = 0;i<10;i++)
		{
			piss.set(i,false);
		}
		piss.set(10,true);
	}
	@Override
	public void show() 
	{
		
	}

	@Override
	public void render(float delta) 
	{	
		g.setCurrentWorld(1);
		g.setSectorFolder(new int[]{500,500});
		camera.update();
		ScreenUtils.clear(0, 0, 0, 1);
		//shit.move(pMove,pTurn);
		//ov.revealArea(shit.getPos().x,shit.getPos().y);
		g.batch.begin();
			Gdx.gl.glEnable(GL20.GL_BLEND);
			g.batch.draw(mainSBS.getRegion(),0,0);
			//shit.draw(g.batch);
			ov.draw(g.batch);
		g.batch.end();
		
	}

	@Override
	public void resize(int width, int height) 
	{
	
		
	}

	@Override
	public void pause() 
	{
	
	}

	@Override
	public void resume() 
	{
	
		
	}

	@Override
	public void hide() 
	{
		
		
	}

	@Override
	public void dispose()
	{
	
		
	}
	public void movePlayer(float m, float t)
	{
		pMove = m;
		pTurn = t;
		
	}
	public void reveal(int x, int y)
	{
		//ov.revealArea(x, y);
	}
}
