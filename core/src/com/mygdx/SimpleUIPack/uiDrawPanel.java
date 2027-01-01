package Main.ApothecaryGuide.SimpleUIPack;


import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

public class uiDrawPanel extends uiPanel
{
	TexturePixmapHandler pmh;
	private Color curC;
	private uiSlider zoomSlider, xSlider, ySlider;
	private boolean drawable = true;
	private float px, py;
	
	public uiDrawPanel(float x, float y, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,258,258),data);
		curC = new Color(1,1,1,1);
		this.type = ui.DrawPanel;
		pmh = new TexturePixmapHandler();
		px = x;
		py = y;
		pmh.newUIPixmap(x, y);
		zoomSlider = new uiSlider(x-136,y,1,4,data);
		xSlider = new uiSlider(x+128,y-136,0,128,data);
		ySlider = new uiSlider(x+160,y,0,128,data);
		
		zoomSlider.startMin();
		ySlider.startMin();
		
		xSlider.horizontal();
		xSlider.startMin();
		
		this.add(xSlider);
		this.add(ySlider);
		this.add(zoomSlider);
	}
	
	public void redraw()
	{
		pmh.newUIPixmap(px, py);
	}
	
	@Override
	public void draw()
	{
		MainApp g = getMainApp();
		OrthographicCamera cam = getCamera();
		if(zoomSlider.clicked)
		{
			setZoom(zoomSlider.getValue());
		}
		if(xSlider.clicked)
		{
			pmh.setTX((int) xSlider.getValue());
		}
		if(ySlider.clicked)
		{
			pmh.setTY((int)ySlider.getValue());
		}
		uiColor = Color.TEAL;
		if(clicked)
		{
			pmh.drawPixel(getLocX()-pmh.getTX(), getLocY()-pmh.getTY(), uiColor);
		}
		zoomSlider.draw();
		xSlider.draw();
		ySlider.draw();
		g.shape.setProjectionMatrix(cam.combined);
		g.shape.begin(ShapeType.Line);
			Gdx.gl.glLineWidth(1);
			g.shape.setColor(uiColor);
			g.shape.rect(VRect.getX(),VRect.getY(),VRect.getWidth()+1,VRect.getHeight()+1);
		g.shape.end();
		
		g.batch.begin();
			pmh.draw(g.batch);
		g.batch.end();
	}
	
	@Override
	public int getLocX()
	{
		return (int) ((super.getLocX()-VRect.x));
	}
	
	@Override
	public int getLocY()
	{
		return (int) (VRect.height-(super.getLocY()-VRect.y));
	}
	
	public void setZoom(float z)
	{
		pmh.setZoom(z);
	}

	public boolean isDrawable()
	{
		return drawable;
	}
	public void setDrawable(boolean b)
	{
		drawable = b;
	}
	public void toggleDrawable()
	{
		if(drawable)
		{
			drawable = false;
		}
		else
		{
			drawable = true;
		}
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		
	}
}
