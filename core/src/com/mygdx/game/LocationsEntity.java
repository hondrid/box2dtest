package com.mygdx.game;
import java.util.ArrayList;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;

public class LocationsEntity
{
	/*
	 *
	 * 
	 */
	ArrayList<EntityVectorBase>[][] galaxy = new ArrayList[1000][1000];
	ArrayList<EntityVectorBase> sectorEnts;
	int sectorCount = 0;
	private int[] curSector = new int[2];
	public LocationsEntity()
	{
		for(int i = 0; i<1000; i++)
		{
			for(int j = 0; j<1000; j++)
			{
				galaxy[i][j] = new ArrayList<EntityVectorBase>();
			}
		}
		// TODO Auto-generated constructor stub
	}
	public void updateSector(int sx, int sy)
	{
		setCurSector(sx,sy);
		if(galaxy[curSector[0]][curSector[1]].size()==0)
		{
			initCurSector(curSector);
			sectorCount++;
			sectorEnts = galaxy[curSector[0]][curSector[1]];
		}
		else
		{
			sectorEnts = retrieveSector(curSector);
		}
	}
	public void updateSector(EntityVectorBase e)
	{
		int[] curSector = e.getSector();
		
		if(galaxy[curSector[0]][curSector[1]].size()==0)
		{
			initCurSector(curSector);
			sectorEnts = galaxy[curSector[0]][curSector[1]];
			sectorEnts.add(e);
			sectorCount++;
		}
		else
		{
			sectorEnts = retrieveSector(curSector);
			sectorEnts.add(e);
		}
	}
	
	public boolean collisionCheck(EntityVectorBase e1, EntityVectorBase e2)
	{
		if(e1!=e2)
		{
			if((e1.getSector()[0]==e2.getSector()[0])&&(e1.getSector()[1]==e2.getSector()[1]))
			{
				if(Intersector.overlapConvexPolygons(e1.getHitPoly(),e2.getHitPoly()))
				{
					e1.setColliding(true);
					e2.setColliding(true);
					collision(e1,e2);
					return true;
				}
				else
				{
					return false;
				}
			}
			else
			{
				return false;
			}
		}
		else
		{
			return false;
		}
	}
	
	
	private void collision(EntityVectorBase e1, EntityVectorBase e2)
	{
		
		if(e1.getColliding()&&e2.getColliding())
		{
			
			Vector2 e1c = new Vector2(e1.getCenterPos());
			Vector2 e2c = new Vector2(e2.getCenterPos());
			
			Vector2 off = e1c.sub(e2c);
			float collisionAng = (off.angleDeg()-180);
			double sinScatter = Math.sin((Math.PI/180)*collisionAng);
			double cosScatter = Math.cos((Math.PI/180)*collisionAng);
			double sp = 0.5*e1.getSpeed();
			double alpha = 1;
			float scatterAng = (float) (Math.atan((sp*sinScatter)/(2*sp-sp*cosScatter)));
			
			float v2f = (float) ((sp*sinScatter)/(alpha*Math.sin(scatterAng)));
			
			//e1.setSpeed(-sp);
			
			if(sp>0.1)
			{
				e1.move(-v2f,0);
				e2.collisionMove(v2f,collisionAng);
			}
			else if(sp<=0.1)
			{
				e1.move(-0.05f,0);
				e2.collisionMove(0.05f,collisionAng);
			}
			else
			{
				e1.move(-v2f,0);
				e2.collisionMove(v2f,collisionAng-180);
			}
		}
	}
	
	private ArrayList<EntityVectorBase> retrieveSector(int[] s) 
	{
		return galaxy[s[0]][s[1]];
	}
	public void initSector(int x, int y)
	{
		galaxy[x][y].add(new EntityAsteroid(x,y));
	}
	public void initCurSector(int[] cur)
	{
		//System.out.println(cur[0] + " "+cur[1]);
		//Asteroids
		for(int i = 0; i<=50; i++)
		{
			galaxy[cur[0]][cur[1]].add(new EntityAsteroid(cur[0],cur[1]));
		}
		galaxy[cur[0]][cur[1]].add(new EntityGrowingAsteroid(cur[0],cur[1]));
	}
	public ArrayList<EntityVectorBase> getCurSectorEnts()
	{
		return sectorEnts;
	}
	public int[] getCurSector()
	{
		return curSector;
	}

	public void setCurSector(int sx, int sy)
	{
		curSector[0] = sx;
		curSector[1] = sy;
	}
	
	public void setCurSector(int[] curSector)
	{
		this.curSector = curSector;
	}
	
	
	
	/*public boolean collisionCheck(Entity e1, Entity e2)
	{
		if(e1!=e2)
		{
			if((e1.getSector()[0]==e2.getSector()[0])&&(e1.getSector()[1]==e2.getSector()[1]))
			{
				if(e1.getId()==0&&e2.getId()==1)
				{
					if(Intersector.overlapConvexPolygons(e1.getHitPoly(),e2.getHitPoly()))
					{
						e1.hit(1);
						e2.hit(1);
						e2.move(e1.getSpeed()/2,e1.getDegrees());
						e1.changeSpeed(-e1.getSpeed()/2);
						return true;
					}
					else
					{
						return false;
					}
				}
				else if(e1.getId()==1&&e2.getId()==1)
				{
			
					if(Intersector.overlapConvexPolygons(e1.getHitPoly(),e2.getHitPoly()))
					{
						e2.move(e1.getSpeed()/2,e1.getHeading());
						e1.move(-e1.getSpeed()/2,-e1.getHeading()*2);
						return true;
					}
					else
					{
						return false;
					}
				}
				else
				{
					return false;
				}
			}
			else
			{
				return false;
			}
		}
		else
		{
			return false;
		}
	}*/
}
