package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;

public class EntityVectorBase extends PolygonSprite
{
	private static String textureFile = "missing.jpg";
	private static TextureEntity img = new TextureEntity(getTextureFile());
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	protected Polygon hitbox = new Polygon(vert);
	
	protected int HP, HPMax, typeid, mass;
	protected float Heading, speed, speedMax = 2f, velHeading;
	protected Vector2 pos = new Vector2(), vel = new Vector2(), centerPos = new Vector2();
	protected int [] sector = new int[2], prevSector = new int[2];
	protected float [] hitVert = {0,0, 0,0, 0,0, 0,0};
	protected boolean moving = false, sectorChange = false, stored = false, Thrust = false,
			colliding = false, init = true, dmgTick = false, dead = false;
	
	public EntityVectorBase()
	{
		super(pr);
		setOrigin(2,2);
		setScale(1f,1f);
		if(HP==0)
		{
			HPMax = 1;
			HP = HPMax;
		}
		hitbox.setOrigin(vert[4]/2, vert[5]/2);
	}
	
	public EntityVectorBase(int sx, int sy)
	{
		super(pr);
		sector[0] = sx;
		sector[1] = sy;
		hitbox.setOrigin(vert[4]/2, vert[5]/2);
	}
	
	public EntityVectorBase(PolygonRegion pr)
	{
		super(pr);

		if(HP==0)
		{
			HPMax = 1;
			HP = HPMax;
		}
		hitbox.setOrigin(vert[4]/2, vert[5]/2);
	}
	
	public EntityVectorBase(String tf)
	{
		super(pr);
		setTextureFile(tf);
	}
	
	public void printStackTace()
	{
		for(StackTraceElement st : Thread.currentThread().getStackTrace())
		{
			 System.out.println(st);
		}
	}
	
	public void update()
	{
		if(!dead)
		{
			centerPos = new Vector2(this.pos.x+16,this.pos.y+16);
			if(pos.x>1920)
			{
				moveSector(0,1);
				pos.set(32, pos.y);
			}
			else if(pos.x<-32)
			{
				moveSector(0,-1);
				pos.set(1888, pos.y);
			}
			if(pos.y>1080)
			{
				moveSector(1,0);
				pos.set(pos.x, 32);
			}
			else if(pos.y<-32)
			{
				moveSector(-1,0);
				pos.set(pos.x, 1058);
			}
			
			if(speed>=speedMax)
			{
				speed = speedMax;
			}
			else if(speed<=-speedMax)
			{
				speed = -speedMax;
			}
			
			if(Heading>360f)
			{
				Heading = Heading - 360f;
			}
			else if(Heading<-360f)
			{
				Heading = Heading + 360f;
			}
			
			if(velHeading>360f)
			{
				velHeading = velHeading - 360f;
			}
			else if(velHeading<-360f)
			{
				velHeading = velHeading + 360f;
			}
			
			if(speed>0.1f)
			{
				moving = true;
				speed -= 0.001f;
			}
			else if(speed<-0.1f)
			{
				moving = true;
				speed += 0.001f;
			}
			else if(speed<0.005f && speed>-0.005f)
			{
				speed = 0f;
				moving = false;
			}
			
			if(colliding)
			{
				colliding = false;
			}
			
			updateHitpos();
			posUpdate();
			hpUpdate();
		}
	}
	
	private void hpUpdate()
	{
		if(init)
		{
			if(HP!=HPMax)
			{
				HP = HPMax;
			}
			init = false;
		}
		if(colliding)
		{
			if(!dmgTick)
			{
				if(HP>0)
				{
					HP--;
					dmgTick = true;
				}
				else
				{
					dead = true;
				}
			}
			else
			{
				dmgTick = false;
			}
		}
		
	}
	
	public void posUpdate()
	{
		if(Thrust)
		{
				
			if(speed>0)
			{
				vel.set(speed,0);
				vel.setAngleDeg(velHeading);
				Thrust = false;
			}
			else if(speed<0)
			{
				vel.set(speed,0);
				vel.setAngleDeg(velHeading-180);
				Thrust = false;
			}
		}
		setRotation(Heading);
		pos.add(vel.x,vel.y);
		pos.lerp(pos,0.5f);
	}
	
	public void collisionMove(float s, float d)
	{
		if(s!=0)
		{
			Thrust = true;
		}
		else
		{
			Thrust = false;
		}
		
		if(inrange(speed+s,-2f,2f))
		{
			speed += s;
		}
		else if(speed+s>=2f)
		{
			speed = 2f;
		}
		else if(speed+s<=-2f)
		{
			speed = -2f;
		}
		if(inrange(Heading+d,Heading-2,Heading+2))
		{
			Heading += d;
			velHeading += d;
		}
		else
		{
			velHeading = d;
		}
		update();
		
	}
	
	public void move(float s, float d)
	{
		if(s!=0)
		{
			Thrust = true;
		}
		else
		{
			Thrust = false;
		}
		
		if(inrange(speed+s,-2f,2f))
		{
			speed += s;
		}
		else if(speed+s>=2f)
		{
			speed = 2f;
		}
		else if(speed+s<=-2f)
		{
			speed = -2f;
		}
		if(inrange(Heading+d,Heading-2,Heading+2))
		{
			Heading += d;
			velHeading += d;
		}
		else
		{
			velHeading = d;
		}
		update();
	}
	
	public void move()
	{
		update();
		Thrust = true;
	}
	
	public void setSector(int sx, int sy)
	{
		sector[0] = sx;
		sector[1] = sy;
	}
	
	public void setSector(int[] s)
	{
		sector[0] = s[0];
		sector[1] = s[1];
	}
	
	public int getSectorX()
	{
		return sector[0];
	}
	
	public int getSectorY()
	{
		return sector[1];
	}
	
	public int[] getSector()
	{
		return sector;
	}
	
	public int[] getPrevSector()
	{
		return prevSector;
	}
	
	public void setPos(float x, float y)
	{
		pos.set(x,y);
	}
	
	public void setPos(float[] p)
	{
		pos.set(p[0],p[1]);
	}
	
	public void setPos(Vector2 data) 
	{
		pos.set(data);
	}
	
	public float[] getPosArr()
	{
		return new float[]{pos.x,pos.y};
	}
	
	public Vector2 getPos()
	{
		return pos;
	}
	
	public void setVel(Vector2 v)
	{
		vel.set(v);
	}
	
	public void setVel(float x, float y)
	{
		vel.set(x,y);
	}
	
	public Vector2 getVel()
	{
		return vel;
	}
	
	public int getMass() 
	{
		return mass;
	}
	public void setMass(int m) 
	{
		mass = m;
	}
	
	public void updateHitpos()
	{
		hitbox.setRotation(Heading);
		hitbox.setPosition(getPos().x, getPos().y);
	}
	
	public float[] getHitVert()
	{
		return hitVert;
	}
	
	public float[] getHitBox()
	{
		return hitbox.getTransformedVertices();
	}
	
	public Polygon getHitPoly()
	{
		return hitbox;
	}
	
	public Vector2 getCenterPos()
	{
		return centerPos;
	}
	
	public void moveSector(int n_s, int e_w)
	{
		this.setSectorChange(true);
		prevSector[0] = sector[0];
		prevSector[1] = sector[1];
		if(n_s>0||n_s<0)
			sector[1] += n_s;
		if(e_w>0||e_w<0)
			sector[0] += e_w;
	}
	
	public boolean getSectorChange() 
	{
		return sectorChange;
	}
	
	public void setSectorChange(boolean sectorChange) 
	{
		this.sectorChange = sectorChange;
	}
	
	public void changedSectors()
	{
		sectorChange = false;
	}
	
	public boolean getMoving() 
	{
		return moving;
	}
	
	public void setMoving(boolean moving) 
	{
		this.moving = moving;
	}
	
	public int getTypeId() 
	{
		return typeid;
	}
	
	public void setTypeId(int id) 
	{
		this.typeid = id;
	}
	
	public int getHP()
	{
		return HP;
	}
	
	public void setHP(int hp)
	{
		this.HP = hp;
	}
	
	public int getHPMax()
	{
		return HPMax;
	}
	
	public void setHPMax(int hp)
	{
		HPMax = hp;
		if(getHP()<=0)
		{
			setHP(1);
		}
	}
	
	public void setSpeed(double s)
	{
		speed = (float) s;
	}
	
	public void setSpeed(float s)
	{
		speed = s;
	}
	
	public float getSpeed()
	{
		return speed;
	}
	
	public void addHeading(float d)
	{
		Heading += d;
	}
	
	public void setHeading(float d)
	{
		Heading = d;
	}
	
	public float getHeading()
	{
		return Heading;
	}
	
	public boolean getColliding()
	{
		return colliding;
	}
	
	public void setColliding(boolean c)
	{
		colliding = c;
	}
	
	public boolean getStored() 
	{
		return stored;
	}
	
	public void setStored(boolean stored) 
	{
		this.stored = stored;
	}
	
	public void draw(PolygonSpriteBatch b)
	{
		b.draw(getRegion(),getPos().x,getPos().y,getOriginX(),getOriginY(),getWidth(),getHeight(),getScaleX(),getScaleY(),getRotation());
	}
	
	public boolean inrange(float n, float min, float max)
	{
		if(n>min&&n<max)
		{
			return true;
		}
		else
		{
			return false;
		}
	}
	
	public void stop()
	{
		moving = false;
		speed = 0;
		vel.set(0,Heading);
	}
	
	public void dispose() 
	{
		img.dispose();
	}

	public static String getTextureFile()
	{
		return textureFile;
	}

	public void setTextureFile(String tF)
	{
		textureFile = tF;
		img.dispose();
		img = new TextureEntity(tF);
	}
	public static TextureEntity getEntityTexture()
	{
		return img;
	}

	public void calcHitVert(Texture t)
	{
		if(!t.getTextureData().isPrepared())
		{
			t.getTextureData().prepare();
		}
		Pixmap sm = t.getTextureData().consumePixmap();
		if(typeid==0)
		{
			boolean [] ps = new boolean[4];
			for(boolean b : ps)
			{
				b = false;
			}
			hitVert[0] = 0;
			hitVert[1] = 0;
			hitVert[2] = 0;
			hitVert[3] = sm.getHeight();
			hitVert[4] = sm.getWidth();
			hitVert[5] = sm.getHeight();
			hitVert[6] = sm.getWidth();
			hitVert[7] = 0;
			for(float x = sm.getWidth(); x>sm.getWidth()/2; x--)
			{
				for(float y = sm.getHeight(); y>sm.getHeight()/2; y--)
				{
					if(colorCheck(sm,x,y)&&!ps[0])
					{
						hitVert[4] = Math.min(hitVert[4], x);
						hitVert[5] = Math.min(hitVert[5], y);
						ps[0] = true;
						break;
					}
				}
				
				for(float y = 0; y<sm.getHeight()/2; y++)
				{
					if(colorCheck(sm,x,y)&&!ps[1])
					{
					
						hitVert[6] = Math.min(hitVert[6], x);
						hitVert[7] = Math.max(hitVert[7], y);
						ps[1] = true;
						break;
					}
				}
			}
			
			for(float x = 0; x<sm.getWidth()/2; x++)
			{
				for(float y = sm.getHeight(); y>sm.getHeight()/2; y--)
				{
					if(colorCheck(sm,x,y)&&!ps[2])
					{
						hitVert[2] = Math.max(hitVert[2], x);
						hitVert[3] = Math.min(hitVert[3], y);
						ps[2] = true;
						break;
					}
				}
				
				for(float y = 0; y<sm.getHeight()/2; y++)
				{
					if(colorCheck(sm,x,y)&&!ps[3])
					{
						hitVert[0] = Math.max(hitVert[0], x);
						hitVert[1] = Math.max(hitVert[1], y);
						ps[3] = true;
						break;
					}
				}
			}
		}
		else
		{
			int w = sm.getWidth(), h = sm.getHeight();
			boolean [] ps = new boolean[6];
			for(int b = 0; b<ps.length; b++)
			{
				ps[b] = false;
			}
			tris = triangleSetup(4);
			hitVert = new float[12];
			hitVert[0] = 0;
			hitVert[1] = h/2;
			hitVert[2] = 0;
			hitVert[3] = h;
			hitVert[4] = w;
			hitVert[5] = h;
			hitVert[6] = w;
			hitVert[7] = h/2;
			hitVert[8] = w;
			hitVert[9] = 0;
			hitVert[10] = 0;
			hitVert[11] = 0;
			for(int x = 0; x<w/2; x++)
			{
				if(colorCheck(sm,x,h/2)&&!ps[0])
				{
					hitVert[0] = Math.max(hitVert[0], x);
					ps[0] = true;
				}
				if(colorCheck(sm,x,h-x)&&!ps[1])
				{
					hitVert[2] = Math.max(hitVert[2], x);
					hitVert[3] = Math.min(hitVert[3], h-x);
					ps[1] = true;
				}
				if(colorCheck(sm,w-x,h-x)&&!ps[2])
				{
					hitVert[4] = Math.min(hitVert[4], w-x);
					hitVert[5] = Math.min(hitVert[5], h-x);
					ps[2] = true;
				}
				if(colorCheck(sm,w-x,h/2)&&!ps[3])
				{
					hitVert[6] = Math.min(hitVert[6], w-x);
					ps[3] = true;
				}
				if(colorCheck(sm,w-x,x)&&!ps[4])
				{
					hitVert[8] = Math.min(hitVert[8], w-x);
					hitVert[9] = Math.max(hitVert[9], x);
					ps[4] = true;
				}
				if(colorCheck(sm,x,x)&&!ps[5])
				{
					hitVert[10] = Math.max(hitVert[10], x);
					hitVert[11] = Math.max(hitVert[11], x);
					ps[5] = true;
				}
			}
		}
		hitbox = new Polygon(hitVert);
	}
	
	public short[] triangleSetup(int n)
	{
		short[] triangles = new short[n*3];
		short pc = 0;
		for(int t = 0; t<triangles.length/3; t++)
		{
			if(t==0)
			{
				triangles[t] = 0;
				pc++;
				triangles[t+1] = 1;
				pc++;
				triangles[t+2] = 2;
			}
			else
			{
				triangles[t*3] = 0;
				triangles[t*3+1] = pc;
				pc++;
				triangles[t*3+2] = pc;
			}
		}
		return triangles;
	}
	public boolean colorCheck(Pixmap p, float x, float y)
	{
		int pixel = p.getPixel((int)x,(int)y);
		Color c = new Color(pixel);
		if(c.a>=0.5)
		{
			return true;
			
		}
		else
		{
			return false;
		}
	}
	/*for(float x = 0; x<sm.getWidth()/2; x++)
	{
		if(colorCheck(sm,x,x)&&!ps[0])
		{
			hitVert[0] = Math.max(hitVert[0], x);
			hitVert[1] = Math.max(hitVert[1], x);
			ps[0] = true;
			System.out.println(x+"0");
		}
		if(colorCheck(sm,x,sm.getHeight()-x)&&!ps[1])
		{
			hitVert[2] = Math.max(hitVert[2], x);
			hitVert[3] = Math.min(hitVert[3], sm.getHeight()-x);
			ps[1] = true;
			System.out.println(x+"1");
		}
		if(colorCheck(sm,sm.getWidth()-x,sm.getHeight()-x)&&!ps[2])
		{
			hitVert[4] = Math.min(hitVert[4], sm.getWidth()-x);
			hitVert[5] = Math.min(hitVert[5], sm.getHeight()-x);
			ps[2] = true;
			System.out.println(x+"2");
		}
		if(colorCheck(sm,sm.getWidth()-x,x)&&!ps[3])
		{
			hitVert[6] = Math.min(hitVert[6], sm.getWidth()-x);
			hitVert[7] = Math.min(hitVert[7], x);
			ps[3] = true;
			System.out.println(x+"3");
		}
	}*/
}
