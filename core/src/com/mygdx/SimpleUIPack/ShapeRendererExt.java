package Main.ApothecaryGuide.SimpleUIPack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ImmediateModeRenderer;
import com.badlogic.gdx.graphics.glutils.ImmediateModeRenderer20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;

/*
 * Add a way to call simple functions that contain the open and close within.
 * for EVERYTHING.
 * 
 */


public class ShapeRendererExt extends ShapeRenderer
{

	private Color color;
	private ImmediateModeRenderer renderer;
	private final Matrix4 projectionMatrix = new Matrix4();
	private boolean matrixDirty = false;
	public ShapeRendererExt () 
	{
		this(5000);
		color = super.getColor();
	}

	public ShapeRendererExt (int maxVertices) 
	{
		this(maxVertices, null);
	}

	public ShapeRendererExt (int maxVertices, ShaderProgram defaultShader) 
	{
		if (defaultShader == null) 
		{
			renderer = new ImmediateModeRenderer20(maxVertices, false, true, 0);
		} else {
			renderer = new ImmediateModeRenderer20(maxVertices, false, true, 0, defaultShader);
		}
		projectionMatrix.setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
		matrixDirty = true;
	}
	public void thickRect(float x, float y, float width, float height, float thickness)
	{
		check(ShapeType.Line, ShapeType.Filled, 8);
		
		super.rectLine(x,y,x+width,y,thickness);
		super.rectLine(x,y,x,y+height,thickness);
		super.rectLine(x+width,y+height,x+width,y,thickness);
		super.rectLine(x+width,y+height,x,y+height,thickness);
		
		
	}

	public void rect(Rectangle rect)
	{
		super.rect(rect.x, rect.y, rect.width, rect.height);
	}

}
