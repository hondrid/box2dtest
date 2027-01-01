package com.mygdx.SimpleUIPack;

import java.util.ArrayList;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;


/*
 * create picture panel.
 * 
 * 
 */
public abstract class JSONDefinitions
{
	public static class ScreenDefinition
	{
		public String screen;
		public uiAnimatedBackgroundDef background;
		public uiBaseDefinition ui;
	}
	
	public static class uiBaseDefinition
	{
	    public String type, Color;
	    public String id;
	    public RectangleParsable VRect;
	    public boolean focusable;
	    public boolean draggable;
	    public boolean toggable;
	    public ArrayList<uiBaseDefinition> subs;
	    
	}
	public static class uiAnimatedBackgroundDef extends uiBaseDefinition
	{
		public String atlas;
		public float frameDur;
		public PlayMode playMode;
		public int currentFrame;
		public String offsetX, offsetY;
		public boolean gradualOffset;
	}
	
	public static class uiPanelDef extends uiBaseDefinition
	{
		public boolean bordered;
		public boolean prime;
		public BitmapFont font;
	}
	
	public static class uiButtonDef extends uiBaseDefinition
	{
		public boolean bordered;
		public String label;
		public String action;
		public Map<String, Object> args;
	}
	
	public static class uiCheckboxDef extends uiButtonDef
	{
		public String text;
	}
	
	public static class uiTextFieldDef extends uiButtonDef
	{
		public boolean set;
		public String initLabel;
	}
	
	public static class uiNumberFieldDef extends uiTextFieldDef
	{
		public int initLabel;
	}
	
	public static class uiSliderDef extends uiButtonDef
	{
		public float min, max, startLoc, value, length;
		public Rectangle moveBounds;
		public boolean inverse;
	}
	
	public static class uiSnapSliderDef extends uiSliderDef
	{
		//unfinished
	}
	
	public static class uiSlider2DDef extends uiSliderDef
	{
		public float length2;
	}
	
	public static class uiScrollPanelDef extends uiPanelDef
	{
		//needs more work but hijacks uibase subs to handle data.
	}
	
	public static class uiDropDownDef extends uiPanelDef
	{
		public boolean opened;
		public byte selected;
		public String[] options;
	}
	public static class uiTabDef
	{
		String tab;
		public ArrayList<uiBaseDefinition> tabsubs;
	}
	public static class uiTabbedPanelDef extends uiPanelDef
	{
		public int Selected;
		public ArrayList<String> options;
		public ArrayList<uiTabDef> subsubs;
		
	}
	
	public static class uiDrawPanelDef extends uiPanelDef
	{
		public Color drawColor;
		public boolean drawable;
		public float px, py;
	}
	
	public static class uiColorablePanelDef extends uiPanelDef
	{
		public Color background;
		public boolean colored;
	}
	
	public static class uiColorPickerDef extends uiPanelDef
	{
		//unsure... maybe even unneeded.
	}
	
	public static class uiLabelPanelDef extends uiColorablePanelDef
	{
		public String label;
		public float fontScale;
		public String textColor;
	}
	
	public static class uiScrollingTextPanelDef extends uiLabelPanelDef
	{
		public int viewing;
		public String fileName;
	}
	
	public static class uiPictureDef extends uiPanelDef 
	{
		public String picture;
	}
	
	public static class uiPictureViewerDef extends uiPictureDef
	{
		
	}
}

