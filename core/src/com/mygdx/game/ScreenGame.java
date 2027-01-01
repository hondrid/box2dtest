package com.mygdx.game;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.SimpleUIPack.ScreenBase;

public class ScreenGame extends ScreenBase
{
	/*
	 * add entity to entity interaction
	 * 	-this should probably done with a quadrant checking system.
	 * 	-to where a moving entity only checks the quadrant they are in for interaction.
	 * 	
	 * 
	 * 
	 */
	
	boolean debug = false, pause = false;
	final MainApp g;
	ArrayList<EntityVectorBase> ents, movingEnts;
	LocationsEntity locs;
	private OrthographicCamera camera;
	private EntityPlayerShip ship;
	private float pMove = 0f, pTurn = 0f;
	private TextureOverlay ov = new TextureOverlay();
	
	BitmapFont font;
	
	public ScreenGame(ArrayList<Object> data) 
	{
		super(data);
		g = (MainApp) getMainApp();
		font = g.getFont();
		camera = getCamera();
		ship = new EntityPlayerShip();
		locs = new LocationsEntity();
		movingEnts = new ArrayList<EntityVectorBase>();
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
		ScreenUtils.clear(0, 0, 0, 1);
		
		if(!pause)
		{
			if(first)
			{
				ship.load(g.loadShip());
				locs.updateSector(ship.getSectorX(),ship.getSectorY());
				ents = locs.getCurSectorEnts();
				g.initSectorFolder(ship.getSector());
				if(g.initOverlay(ship.getSector()))
				{
					ov.loadFromPng(g.loadOverlay());
				}
				else
				{
					ov.newOverlay();
				}
				first = false;
			}
			
			
			camera.update();
			g.batch.setProjectionMatrix(camera.combined);
			
			ship.move(pMove,pTurn);
			
			if(ship.getSectorChange())
			{
				g.setSectorFolder(ship.getSector());
				
				g.saveOverlay(ov.getPixmapHandle());
				//ov.savePMHToPNG(g.prevSectorDir);
				
				if(g.checkOverlay())
				{
					ov.loadFromPng(g.loadOverlay());
				}
				else
				{
					ov.newOverlay();
				}
				locs.updateSector(ship.getSector()[0],ship.getSector()[1]);
				ents = locs.getCurSectorEnts();
				g.saveShipData(ship);
				ship.changedSectors();
			}
			
		
			for(EntityVectorBase e : ents)
			{
				e.update();
				locs.collisionCheck(ship,e);
				if(e.getMoving()&&e.getStored()==false)
				{
					movingEnts.add(e);
					e.setStored(true);
				}
			}
			
			if(movingEnts.size()!=0)
			{
				for(int i = 0; i<movingEnts.size(); i++)
				{
					
					EntityVectorBase e = movingEnts.get(i);
					if(e.getMoving())
					{
						for(EntityVectorBase e2 : ents)
						{
							locs.collisionCheck(e,e2);
						}
						
						e.move();
						
						
						if(e.getSectorChange())
						{
							locs.updateSector(e);
							ents.remove(e);
							e.setSectorChange(false);
						}
						
					}
					else
					{
						e.setStored(false);
						movingEnts.remove(i);
					}
				}
			}
			
			
			//HP check
			for(int i = 0; i<ents.size(); i++)
			{
				EntityVectorBase e = ents.get(i);
				if(e.getHP()<=0&&e.getTypeId()!=0)
				{
					ents.remove(i);
					e.dispose();
				}
			}
			
			//draw
			g.batch.begin();
				Gdx.gl.glEnable(GL20.GL_BLEND);
				Backdrop.draw(g.batch);
				ship.draw(g.batch);
				for(EntityVectorBase e : ents)
				{
					if(e.getTypeId()==1)
					{
						if(e.getSector()[0]==ship.getSector()[0]&&e.getSector()[1]==ship.getSector()[1])
						{
							e.draw(g.batch);
						}
						else
						{
							e.dispose();
						}
					}
					else if(e.getTypeId()==2)
					{
						((EntityGrowingAsteroid)e).drawPM(g.batch);
					}
				}
				ov.revealArea(ship.getPos().x, 1080-ship.getPos().y);
				ov.draw(g.batch);
				drawHUD();
				
			g.batch.end();
			

			
			
			debug();
		}
		else
		{
			super.render(delta); // draws the pause menu from the layout
		}
	}
	private void debug()
	{
		
		if(debug)
		{
			//System.out.println("Ship Ang:"+ship.getHeading());
			g.shape.setProjectionMatrix(camera.combined);
			g.shape.begin(ShapeType.Line);
			g.shape.setColor(Color.GREEN);
			g.shape.polygon(ship.getHitBox());
			for(EntityVectorBase e : ents)
			{
				g.shape.polygon(e.getHitBox());
			}
			g.shape.rect(ship.getCenterPos().x,ship.getCenterPos().y,1f,1f);
			
			g.shape.end();
			g.batch.begin();
			for(EntityVectorBase e : ents)
			{
				String l = ""+e.getHP();
				font.draw(g.batch, l, e.getX()+e.getWidth(),e.getY()+e.getHeight());
			}
			g.batch.end();
		}
	}
	private void drawHUD() 
	{
		
		
		font.getData().setScale(0.75f,0.75f);
		DecimalFormat df = new DecimalFormat("##.##");
		df.setRoundingMode(RoundingMode.DOWN);
		String SpeedLabel = "Speed: "+df.format(ship.getSpeed())+" px/s";
		font.draw(g.batch, SpeedLabel, 8, 24);
		
		String sectorLabel = "Sector [" + ship.getSector()[0] + "][" + ship.getSector()[1]+"]";
		font.draw(g.batch, sectorLabel, 168, 24);
		
		g.shape.setProjectionMatrix(camera.combined);
		
		
		font.getData().setScale(1f,1f);
	}

	@Override
	public void resize(int width, int height)
	{
		// TODO Auto-generated method stub
		
	}

	public void resumeGame()
	{
		setPause(false);
		g.saveCurOverlay(ov.getPixmapHandle());
	}
	
	public void saveAndExit()
	{
		setPause(false);
		g.saveCurOverlay(ov.getPixmapHandle());
		dispose();
		Gdx.app.exit();
	}
	
	public void saveAndQuitToMenu()
	{
		setPause(false);
		g.saveShipData(ship);
		g.saveCurOverlay(ov.getPixmapHandle());
		dispose();
		g.changeScreen("MainMenu");
	}

	// Called when the window is minimised; the in-game menu is Escape.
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
		// TODO Auto-generated method stub
		
	}
	public void setDebug(boolean b)
	{
		debug = b;
	}
	public boolean getDebug()
	{
		return debug;
	}
	public void setPause(boolean b)
	{
		pause = b;
	}
	public boolean getPaused()
	{
		return pause;
	}
	public void movePlayer(float m, float t)
	{
		pMove = m;
		pTurn = t;
		
	}
	public EntityPlayerShip getShip()
	{
		return ship;
	}
	@Override
	public void dispose() 
	{
		ship.dispose();
	}
	

}
