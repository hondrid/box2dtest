package com.mygdx.game;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.uiButton;

public class ScreenMainMenu extends ScreenBase
{

	private final MainApp g;
	private final BitmapFont f;
	private final GlyphLayout title, title2;
	private uiButton startB;
	
	public ScreenMainMenu(ArrayList<Object> data)
	{
		super(data);
		g = (MainApp) getMainApp();
		f = g.getTitleFont();
		f.getData().setScale(3f);
		title = new GlyphLayout(f, "Rogue Space");
		title2 = new GlyphLayout(f, "Fortress");
	}
	
	@Override
	protected void onBuilt()
	{
		startB = find("start");
	}

	@Override
	public void render(float delta) 
	{
		startB.setLabel(g.getWorldsExist() ? "Start" : "New Game");
		ScreenUtils.clear(0, 0, 0, 1);
		g.batch.setProjectionMatrix(getCamera().combined);
		drawTitle();
		super.render(delta);
	}
	
	private void drawTitle() 
	{
		g.batch.begin();
			Backdrop.draw(g.batch);
			f.setColor(Color.WHITE);
			f.draw(g.batch,title,getRWidth()/2-title.width/2,getRHeight()*3/4);
			f.draw(g.batch,title2,getRWidth()/2-title2.width/2,getRHeight()*3/4-title.height*1.3f);
		g.batch.end();	
	}

	@Override
	public void dispose() 
	{
	}
}
