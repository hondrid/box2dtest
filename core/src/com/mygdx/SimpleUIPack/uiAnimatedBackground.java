package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiAnimatedBackgroundDef;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class uiAnimatedBackground extends uiBase
{
	public Animation<TextureRegion> backgroundAnim;
	private TextureAtlas animAtlas;
	public PlayMode mode = PlayMode.NORMAL;
	public float stateTime, frameTime = 0.1f, offsetX = 0f, offsetY = 0f, offsetXMax = 0f, offsetYMax = 0f;
	public int frames, currentFrame;
	public boolean play = false, finished = false, gradualOffset = false;
	
	public static int rwidth = Gdx.graphics.getWidth();
	public static int rheight = Gdx.graphics.getHeight();
	
	public uiAnimatedBackground(ArrayList<Object> data) 
	{
		super(data);
		this.type = ui.AnimatedBackground;
		setFocusable(false);
		animAtlas = new TextureAtlas();
		backgroundAnim = new Animation<TextureRegion>(frameTime, animAtlas.getRegions(), mode);
		
		initVRect(0,0,rwidth,rheight);
		stateTime = 0f;
	}
	
	public uiAnimatedBackground(String atlasN, ArrayList<Object> data)
	{
		super(data);
		this.type = ui.AnimatedBackground;
		setFocusable(false);
		animAtlas = new TextureAtlas(atlasN);
		String atlasInternalName = "";
		if(atlasN.contains("/"))
		{
			String[] atlasNP = atlasN.split("/");
			atlasInternalName = atlasNP[atlasNP.length-1];
			atlasInternalName = atlasInternalName.substring(0,atlasInternalName.length()-6);
		}
		else
		{
			atlasInternalName = atlasN.substring(0,atlasN.length()-6);
		}
		backgroundAnim = new Animation<TextureRegion>(frameTime, animAtlas.findRegions(atlasInternalName), mode);

		frames = backgroundAnim.getKeyFrames().length-1;
		initVRect(0,0,rwidth,rheight);
		stateTime = 0f;
		setCurrentFrame(0);
	}
	
	public uiAnimatedBackground(String atlasN, ArrayList<Object> data, float frametime) 
	{
		super(data);
		this.type = ui.AnimatedBackground;
		setFocusable(false);
		animAtlas = new TextureAtlas(atlasN);
		backgroundAnim = new Animation<TextureRegion>(frametime, animAtlas.findRegions(atlasN.substring(0,atlasN.length()-6)), mode);
		
		frames = backgroundAnim.getKeyFrames().length-1;
		initVRect(0,0,rwidth,rheight);
		stateTime = 0f;
	}
	
	public uiAnimatedBackground(String atlasN, ArrayList<Object> data, float frametime, PlayMode m) 
	{
		super(data);
		this.type = ui.AnimatedBackground;
		setFocusable(false);
		animAtlas = new TextureAtlas(atlasN);
		backgroundAnim = new Animation<TextureRegion>(frametime, animAtlas.findRegions(atlasN.substring(0,atlasN.length()-6)), m);
		
		frames = backgroundAnim.getKeyFrames().length-1;
		initVRect(0,0,rwidth,rheight);
		stateTime = 0f;
	}
	
	@Override
	public void draw()
	{
		if(play)
		{
			stateTime += Gdx.graphics.getDeltaTime();
		}
		currentFrame = backgroundAnim.getKeyFrameIndex(stateTime);
		if(currentFrame>=frames&&mode==PlayMode.NORMAL)
		{
			stop();
		}
		if(gradualOffset)
		{
			offsetX = offsetXMax*((float)currentFrame/frames);
			offsetY = offsetYMax*((float)currentFrame/frames);
		}

		TextureRegion currentFrame = backgroundAnim.getKeyFrame(stateTime, true);
		float regionH = currentFrame.getRegionHeight();
		float regionW = currentFrame.getRegionWidth();
		float regionRatioH = regionH/VRect.height;
		float regionRatioW = regionW/VRect.width;
		float AspectRatio = 0f;
		MainApp g = getMainApp();
		g.batch.begin();
			if(regionRatioH>regionRatioW)
			{
				AspectRatio = regionH/regionW;
				float width = VRect.height/AspectRatio;
				g.batch.draw(currentFrame, VRect.x+offsetX, VRect.y+offsetY, width, VRect.height);
			}
			else
			{
				AspectRatio = regionW/regionH;
				float height = VRect.width/AspectRatio;
				g.batch.draw(currentFrame, VRect.x+offsetX, VRect.y+offsetY, VRect.width, height);
			}
		g.batch.end();
		if(super.getSubs().size()!=0)
		{
			for(uiBase b : super.getSubs())
			{
				b.draw();
			}
		}
	}
	
	public Animation<TextureRegion> getBackgroundAnim()
	{
		return backgroundAnim;
	}
	
	public void setAtlas(String atlasN)
	{
		animAtlas = new TextureAtlas(atlasN);
		backgroundAnim = new Animation<TextureRegion>(frameTime, animAtlas.findRegions(atlasN.substring(0,atlasN.length()-6)), mode);
		frames = backgroundAnim.getKeyFrames().length-1;
	}
	public int getCurrentFrame()
	{
		return frames;
	}
	public void setCurrentFrame(int f)
	{
		float frameDur = backgroundAnim.getFrameDuration();
		float curFrameTime = f*frameDur;
		stateTime = curFrameTime;
	}
	
	public void setFrameTime(float t)
	{
		frameTime = t;
		backgroundAnim.setFrameDuration(frameTime);
	}
	
	public float getOffsetX()
	{
		return offsetX;
	}
	
	public float getOffsetY()
	{
		return offsetY;
	}
	
	public void setOffsetX(float x)
	{
		offsetX = x;
	}
	
	public void setOffsetY(float y)
	{
		offsetY = y;
	}
	
	public PlayMode getMode()
	{
		return mode;
	}
	
	public void setMode(PlayMode m)
	{
		mode = m;
		backgroundAnim.setPlayMode(mode);
	}
	
	public void setGradualOffset(boolean b)
	{
		gradualOffset = b;
		offsetXMax = offsetX;
		offsetX = 0;
		offsetYMax = offsetY;
		offsetY = 0;
	}
	
	public boolean animationComplete()
	{
		return finished;
	}
	
	public void play()
	{
		finished = false;
		play = true;
	}
	
	public void stop()
	{
		finished = true;
		play = false;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiAnimatedBackgroundDef d = (uiAnimatedBackgroundDef) def;
		uiAnimatedBackground e = this;
		if(d.atlas!=null)
		{
			e.setAtlas(d.atlas);
		}
		
		if(d.offsetX!=null)
		{
			e.setOffsetX(DP.parseString(d.offsetX,0,0,0,0));
		}
		if(d.offsetY!=null)
		{
			e.setOffsetY(DP.parseString(d.offsetY,0,0,0,0));
		}
		if(d.currentFrame!=0)
		{
			e.setCurrentFrame(d.currentFrame);
		}
		e.setFocusable(false);
	}
}
