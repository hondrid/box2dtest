package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public interface UIRendering
{
	boolean[] status = new boolean[4];
	
	void draw();
	
	float[] HSV = new float[3];
	
	void initVRect(float x, float y, float w, float h);
	void initVRect(Rectangle r);
	void updateSubs(Rectangle r);
}
