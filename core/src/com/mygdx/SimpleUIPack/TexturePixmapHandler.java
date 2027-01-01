package Main.ApothecaryGuide.SimpleUIPack;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap.Blending;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;

import java.nio.ByteBuffer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

/* Expand this to contain drawing methods for use with both uiColorPicker, 
 * 	and uiEditablePanel.
 * 
 * 
 */

public class TexturePixmapHandler extends Texture implements Disposable
{
	
	private boolean dirty;
	private final static Pixmap.Format F = Pixmap.Format.RGBA8888;
	private static int width = 256;
	private static int height = 256;
	private float x, y, zoom = 1, invzoom = 1, rotation = 0;
	private int tX = 0, tY = 0;
	private static Pixmap pm = new Pixmap(width,height,F);
	private static Color ALPHA = new Color(0,0,0,0);
	
	public TexturePixmapHandler()
	{
		super(pm);
	}
	
	public TexturePixmapHandler(float x, float y, float w, float h)
	{
		this();
		this.newPixmap(x, y, (int)w, (int)h);
	}

	public void updatePM()
	{
		if(dirty)
		{
			this.draw(pm, 0, 0);
			dirty = false;
		}
	}
	
	public void drawPixel(float x, float y, Color c)
	{
		drawPixel((int)x,(int)y,c);
	}
	
	public void drawPixel(int px, int py, Color c)
	{
		pm.setBlending(Blending.None);
		pm.setColor(c);
		pm.drawPixel(px, py);
		dirty = true;
	}
	
	public void fillRect(Rectangle r)
	{
		pm.setBlending(Blending.None);
		pm.setColor(Color.BROWN);
		pm.fillRectangle((int)r.x, (int)r.y, (int)r.width, (int)r.height);
		dirty = true;
	}
	
	
	
	public void draw(PolygonSpriteBatch b)
	{
		updatePM();
		b.draw(	this, x+(zoom-1), y+(zoom-1),
				width/2, height/2,
				width*invzoom, height*invzoom,
				zoom, zoom, rotation,
				tX, tY, 
				(int) (pm.getWidth()*invzoom), (int) (pm.getHeight()*invzoom),
				false,false );
	}
	
	public void draw(PolygonSpriteBatch b, Rectangle bounds) 
	{
		updatePM();
		b.draw( this, bounds.x, bounds.y, bounds.width/2, bounds.height/2,
				bounds.width, bounds.height,
				1.05f, 0.95f, rotation,
				0, 0, pm.getWidth(), pm.getHeight(),
				false, false
				);
	}
	
	public void draw(PolygonSpriteBatch b, float vbx, float vby, float r)
	{
		updatePM();
		b.draw(	this, vbx, vby,
				width/2, height/2,
				width, height,
				1f, 1f, r,
				0, 0, 
				width, height,
				false,false);
		
		
		/*Texture texture, float x, float y, 
		//float originX, float originY, float width, float height, 
		 * float scaleX, float scaleY, float rotation, 
		 * int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY
		 */
	}
	
	public void setXY(float x, float y)
	{
		this.x = x-width/2;
		this.y = y-height/2;
	}
	
	public void newUIPixmap(Rectangle r)
	{
		this.width = (int) r.width;
		this.height = (int) r.height;
		this.x = r.x-width/2;
		this.y = r.y-height/2;
		rotation = 0;
		pm.setColor(ALPHA);
		pm.fill();
		pm.setColor(Color.RED);
		pm.drawRectangle((int)this.x-1, (int)this.y-1, width-1, height-1);
		dirty = true;
	}
	
	public void newUIPixmap(float x, float y)
	{
		this.x = x;
		this.y = y;
		rotation = 0;
		pm.setColor(ALPHA);
		pm.fill();
		pm.setColor(Color.RED);
		pm.drawRectangle((int)this.x-1, (int)this.y-1, width-1, height-1);
		dirty = true;
	}
	
	public void newUIPixmap(float x, float y, float w, float h)
	{
		this.width = (int) w;
		this.height = (int) h;
		this.x = x;
		this.y = y;
		rotation = 0;
		pm.setColor(ALPHA);
		pm.fill();
		pm.setColor(Color.RED);
		pm.drawRectangle((int)this.x-1, (int)this.y-1, width-1, height-1);
		dirty = true;
	}
	
	public void newPixmap(float x, float y, int w, int h)
	{
		this.x = x;
		this.y = y;
		width = w;
		height = h;
		pm = new Pixmap(width,height,F);
		pm.setColor(ALPHA);
		pm.fill();
	}
	
	public void newPixmap(int x, int y, float w, float h)
	{
		this.x = x;
		this.y = y;
		width = (int) w;
		height = (int) h;
		pm = new Pixmap(width,height,F);
		pm.setColor(ALPHA);
		pm.fill();
	}
	
	public void newPixmap(float x, float y, float w, float h)
	{
		this.x = x;
		this.y = y;
		width = (int) w;
		height = (int) h;
		pm = new Pixmap(width,height,F);
		pm.setColor(Color.WHITE);
		pm.fill();
		dirty = true;
	}
	
	public void setupForExport()
	{
		for(int x = 0; x<pm.getWidth(); x++)
		{
			for(int y = 0; y<pm.getHeight(); y++)
			{
				int temp = pm.getPixel(x,y);
				Color tempColor = new Color();
				Color.rgba8888ToColor(tempColor, temp);
				
				if(tempColor==Color.BLACK)
				{
					pm.setColor(ALPHA);
					pm.drawPixel(x, y);
				}
			}
		}
	}
	
	public void zoom()
	{
		if(zoom<4)
		{
			zoom += 0.1;
			invzoom = 1/zoom;
		}
		else
		{
			zoom = 4;
			invzoom = 0.25f;
		}
	}
	
	public void setZoom(float z)
	{
		if(z>=1&&z<=4)
		{
			zoom = z;
			invzoom = 1/z;
		}
		else
		{
			if(z<1)
			{
				zoom = 1;
				invzoom = 1;
			}
			if(z>4)
			{
				zoom = 4;
				invzoom = 0.25f;
			}
		}
	}
	
	public float getZoom()
	{
		return zoom;
	}
	
	public void setPos(float x, float y)
	{
		this.x = x;
		this.y = y;
	}
	
	public void setTX(int x)
	{
		tX = x;
	}
	
	public void setTY(int y)
	{
		tY = y;
	}
	public int getTX()
	{
		return tX;
	}
	public int getTY()
	{
		return tY;
	}
	public Pixmap getPixmap()
	{
		return pm;
	}
	
	public void setPixmap(Texture t)
	{
		//System.out.println(t);
		pm.dispose();
		t.getTextureData().prepare();
		width = t.getWidth();
		height = t.getHeight();
		pm = t.getTextureData().consumePixmap();
		dirty = true;
	}

	public Texture getTexture()
	{
		return this;
	}
	
	public int getWidth()
	{
		return width;
	}
	
	public int getHeight()
	{
		return height;
	}
	
	@Override
	public void dispose() 
	{
		pm.dispose();
		super.dispose();
	}
	public float getRotation()
	{
		return rotation;
	}
	public void setRotation(float r)
	{
		rotation = r;
	}
}
