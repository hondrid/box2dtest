package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonRegion;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiPictureDef;

public class uiPicture extends uiPanel
{ 
	static Texture picture = new Texture("ButtonBase.png");
	static TextureRegion textureReg = new TextureRegion(picture);
	static Affine2 tr = new Affine2();
	float originX = 0, originY = 0;
	
	public uiPicture(Rectangle r, ArrayList<Object> data)
	{
		super(r,data);
		
	}
	
	@Override
	public void draw()
	{
		if(first)
		{
			originX = VRect.getWidth() / 2f;
			originY = VRect.getHeight() / 2f;
		}
		MA.batch.begin();
			MA.batch.draw(textureReg,
			    VRect.getX(), VRect.getY(),
			    originX, originY,
			    VRect.getWidth(), VRect.getHeight(),
			    1f, 1f,          // scaleX, scaleY
			    -90          // in degrees
			);
		MA.batch.end();
		super.draw();
	}
	
	
	
	public Texture getPicture()
	{
		return picture;
	}
	
	public void setPicture(String path)
	{
		if (picture != null) picture.dispose();
		picture = new Texture(path);
		textureReg.setTexture(picture);

	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiPictureDef d = (uiPictureDef) def;
		uiPicture e = this;
		
		if(d.picture!=null)
		{
			e.setPicture(d.picture);
		}
	}
}
