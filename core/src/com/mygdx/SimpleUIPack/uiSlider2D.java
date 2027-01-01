package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiSlider2DDef;

public class uiSlider2D extends uiSlider
{
	private float length2 = 64;
	public uiSlider2D(float x, float y, int min, int max, float L, float L2, ArrayList<Object> data)
	{
		super(x, y, min, max, L, data);
		type = ui.Slider2D;
		setWidth(12f);
		setHeight(12f);
		length2 = L2;
		initMoveBounds(x, y, L, L2);
		verticalLock(false);
		horizontalLock(false);
	}
	
	@Override
	public void initMoveBounds(float x, float y)
	{
		setMoveBounds(new Rectangle(x,y,length,length2));
		setSafetyBounds(new Rectangle(moveBounds.x-moveBounds.width*0.025f, moveBounds.y-moveBounds.height*0.025f, moveBounds.width*1.05f, moveBounds.height*1.05f));
	}
	
	public void initMoveBounds(float x, float y, float L, float L2)
	{
		setMoveBounds(new Rectangle(x,y,L,L2));
	}

	@Override
	public void draw()
	{
		MainApp g = getMainApp();
		OrthographicCamera cam = getCamera();
		super.draw();
		g.shape.begin(ShapeType.Line);
			Gdx.gl.glLineWidth(1);
			g.shape.setColor(uiColor);
			g.shape.rect(getMoveBounds());
		g.shape.end();
	}
	
	public float getLength2()
	{
		return length2;
	}
	
	public void setLength2(float l)
	{
		length2 = l;
		initMoveBounds(VRect.getX(),VRect.getY());
	}

	@Override
	public void configure(uiBaseDefinition def)
	{
		uiSlider2DDef d = (uiSlider2DDef) def;
		uiSlider2D e = this;
		if(d.length2!=0)
		{
			e.setLength2(d.length2);
		}
	}
}
