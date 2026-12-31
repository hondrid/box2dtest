package com.mygdx.game.oldUI;



import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.PolygonSprite;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;

public class Entity extends PolygonSprite
{

	/*
	 * Maybe add a screen section counter to figure out a way for entities to collide.
	 * 
	 * /
	 */
	private int HP, id;
	private double cos, sin, dTheta;
	private float speed, deg, heading;
	private int [] sector = new int[2], prevSector = new int[2];
	private float [] pos = new float[2];
	private Vector2 v = new Vector2();
	private boolean moving = false, sectorChange = false, stored = false, colliding = false;
	private static Texture img = new Texture("missing.jpg");
	private static float[] vert = {0,0, 0,32, 32,32, 32,0};
	private static short[] tris = {0,1,2,0,3,2};
	private static TextureRegion tr = new TextureRegion(img);
	private static PolygonRegion pr = new PolygonRegion(tr,vert,tris);
	Polygon hitbox = new Polygon(vert);
	public Entity()
	{
		super(pr);
		initEnt();
	}
	public Entity(int sx, int sy)
	{
		super(pr);
		sector[0] = sx;
		sector[1] = sx;
	}
	public Entity(PolygonRegion pr) 
	{
		super(pr);
		initEnt();
	}
	public Entity(PolygonRegion pr, int sx, int sy)
	{
		super(pr);
		sector[0] = sx;
		sector[1] = sy;
	}
	public void initEnt()
	{
		setOrigin(2,2);
		setScale(1f,1f);
		if(HP==0)
		{
			HP = 1;
		}
	}
	public void update() 
	{
		if(pos[0]>1920)
		{
			moveSector(0,1);
			pos[0] = 32;
		}
		else if(pos[0]<-32)
		{
			moveSector(0,-1);
			pos[0] = 1888;
		}
		if(pos[1]>1080)
		{
			moveSector(1,0);
			pos[1] = 32;
		}
		else if(pos[1]<-32)
		{
			moveSector(-1,0);
			pos[1] = 1058;
		}
		if(speed>=2f)
		{
			speed = 2f;
		}
		else if(speed<=-2f)
		{
			speed = -2f;
		}
		if(deg>360f)
		{
			deg = deg - 360f;
		}
		else if(deg<-360f)
		{
			deg = deg + 360f;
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
		setHitpos(pos[0],pos[1]);
	}
	public void posUpdate(double degree)
	{
		dTheta = Math.toRadians(degree);
	    sin = Math.sin(dTheta);
	    cos = Math.cos(dTheta);
	    
	    pos[0] += speed*cos;
	    pos[1] += speed*sin;
	    setHitpos(pos[0],pos[1]);
	}
	public void update(float s, float d)
	{
		update();
		deg += d;
		speed += s;
		if(d!=0)
		{
			setRotation(deg);
			hitbox.setRotation(deg);
		}
		
		posUpdate(deg);
	}
	public void move()
	{
		update();
		posUpdate(heading);
	}
	
	public void move(float s, float d)
	{
		update();
		if((speed+s)<2f&&(speed+s)>-2f)
		{
			speed += s;
		}
		
		if(heading!=d)
		{
			heading = d;
		}
		
		posUpdate(heading);
	}
	
	public void changeSpeed(float f)
	{
		speed += f;
	}
	
	public void setSpeed(float f)
	{
		speed = f;
	}
	public float getSpeed()
	{
		return speed;
	}
	
	public void setSectorChange(boolean b)
	{
		sectorChange = b;
	}
	
	public boolean getSectorChange()
	{
		return sectorChange;
	}
	public void changeDegrees(float d)
	{
		deg += d;
		hitbox.setRotation(deg);
	}
	public void setDegrees(float d)
	{
		deg = d;
		hitbox.setRotation(deg);
	}
	
	public float getDegrees()
	{
		return deg;
	}
	
	public void setPos(float x2, float y2)
	{
		pos[0] = x2;
		pos[1] = y2;
	}
	
	public void setPos(float[] p)
	{
		pos = p;
	}
	
	public float[] getPos()
	{
		return pos;
	}
	
	public void setHitpos(float hx, float hy)
	{
		hitbox.setPosition(hx,hy);
	}
	
	public float[] getHitbox()
	{
		return hitbox.getTransformedVertices();
	}
	
	public Polygon getHitPoly()
	{
		return hitbox;
	}
	
	public void moveSector(int n_s, int e_w)
	{
		prevSector[0] = sector[0];
		prevSector[1] = sector[1];
		if(n_s>0||n_s<0)
			sector[1] += n_s;
		if(e_w>0||e_w<0)
			sector[0] += e_w;
		sectorChange = true;
	}
	
	public int[] getPrevSector()
	{
		return prevSector;
	}
	
	public int[] getSector()
	{
		return sector;
	}
	
	public void setSector(int sx, int sy)
	{
		sector[0] = sx;
		sector[1] = sy;
	}
	
	public void draw(PolygonSpriteBatch b)
	{
		b.draw(getRegion(),getPos()[0],getPos()[1],getOriginX(),getOriginY(),getWidth(),getHeight(),getScaleX(),getScaleY(),getRotation());
	}
	
	public boolean getMoving()
	{
		return moving;
	}
	public boolean setStored(boolean b)
	{
		stored = b;
		return stored;
	}
	public void dispose()
	{
		img.dispose();
	}
	public boolean getStored() 
	{
		return stored;
	}
	public int getId() 
	{
		return id;
	}
	public void setId(int idi) 
	{
		id = idi;
	}
	public void hit(int dam)
	{
		HP -= dam;
	}
	public int getHP()
	{
		return HP;
	}
	public void setHP(int hp)
	{
		this.HP = hp;
	}
	public boolean getColliding() 
	{
		return colliding;
	}
	public void setColliding(boolean c) 
	{
		colliding = c;
	}
	public float getHeading()
	{
		return heading;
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
	public Vector2 getV() {
		return v;
	}
	public void setV(Vector2 v) {
		this.v = v;
	}
}
