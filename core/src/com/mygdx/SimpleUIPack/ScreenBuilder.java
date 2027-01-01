package com.mygdx.SimpleUIPack;

import java.lang.reflect.Constructor;
import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Json;

import com.mygdx.game.MainApp;
import com.mygdx.SimpleUIPack.JSONDefinitions.ScreenDefinition;

public class ScreenBuilder
{
	private static DynamicParser DP = new DynamicParser();
	private static int ScreenCount = 0;
	public static ScreenBase buildScreen(String screenPath, ArrayList<Object> appData) 
	{
		return buildScreen(screenPath, appData, ScreenBase.class);
	}

	public static <T extends ScreenBase> T buildScreen(String screenPath, ArrayList<Object> appData, Class<T> screenClass) 
	{
        Json json = new Json();
        FileHandle file = Gdx.files.internal(screenPath);
        
        json.setTypeName("type");
        json.addClassTag("uiPanel",JSONDefinitions.uiPanelDef.class);
        json.addClassTag("uiButton",JSONDefinitions.uiButtonDef.class);
        json.addClassTag("uiCheckbox",JSONDefinitions.uiCheckboxDef.class);
        json.addClassTag("uiTextField",JSONDefinitions.uiTextFieldDef.class);
        json.addClassTag("uiNumberField",JSONDefinitions.uiNumberFieldDef.class);
        json.addClassTag("uiSlider",JSONDefinitions.uiSliderDef.class);
        json.addClassTag("uiSlider2D",JSONDefinitions.uiSlider2DDef.class);
        json.addClassTag("uiScrollPanel",JSONDefinitions.uiScrollPanelDef.class);
        json.addClassTag("uiDropDown",JSONDefinitions.uiDropDownDef.class);
        json.addClassTag("uiDrawPanel",JSONDefinitions.uiDrawPanelDef.class);
        json.addClassTag("uiColorablePanel",JSONDefinitions.uiColorablePanelDef.class);
        json.addClassTag("uiColorPicker",JSONDefinitions.uiColorPickerDef.class);
        json.addClassTag("uiLabelPanel",JSONDefinitions.uiLabelPanelDef.class);
        json.addClassTag("uiScrollingTextPanel",JSONDefinitions.uiScrollingTextPanelDef.class);
        json.addClassTag("uiAnimatedBackground",JSONDefinitions.uiAnimatedBackgroundDef.class);
        json.addClassTag("uiTabbedPanel",JSONDefinitions.uiTabbedPanelDef.class);
        json.addClassTag("uiPicture",JSONDefinitions.uiPictureDef.class);
        json.addClassTag("uiPictureViewer",JSONDefinitions.uiPictureViewerDef.class);
        
        ScreenDefinition def = json.fromJson(ScreenDefinition.class, file);
        Screens type = Screens.register(ScreenCount, def.screen, screenClass);
        ScreenCount++;
        
		appData.set(2,type);
		ScreenBase element = createFromEnum(type, def, appData);
		appData.set(1, element.getCamera());
		type.setInstance(element);
		element.setInfo(type);

        if (def.background != null) 
        {
            ui t = ui.fromName(def.background.type);
            try 
            {
            	RectangleParsable d = def.background.VRect;
        		Rectangle rect = new Rectangle();
            	if(d!=null)
            	{
	        		if(d.xs!=null||d.ys!=null||d.ws!=null||d.hs!=null)
	        		{
	        			rect = new RectangleParsable(d.xs, d.ys, d.ws, d.hs);
	        		}
	        		else if(d.x!=0||d.y!=0||d.w!=0||d.h!=0)
	        		{
	        			rect = new Rectangle(d.x, d.y, d.w, d.h);
	        		}
	        		else
	        		{
	        			rect = new Rectangle(0,0,0,0);
	        		}
            	}
        		
                uiAnimatedBackground bg = (uiAnimatedBackground) t.uiClass.getConstructor(String.class, ArrayList.class).newInstance(def.background.atlas,appData);
    			if(def.background.offsetX!=null)
    			{
    				bg.setOffsetX(DP.parseString(def.background.offsetX,0,0,0,0));
    			}
    			if(def.background.offsetY!=null)
    			{
    				bg.setOffsetY(DP.parseString(def.background.offsetY,0,0,0,0));
    			}
    			bg.setGradualOffset(def.background.gradualOffset);
    			bg.setCurrentFrame(def.background.currentFrame);
    			bg.VRect.set(rect);
                element.push(bg);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        if (def.ui != null) 
        {
            uiBase rootUI = uiBuilder.buildUI(def.ui, appData);
            element.setRootUI(rootUI);
        }
        
        if(((MainApp)appData.get(0)).debug) 
        {
        	System.out.println(element+" initialized.");
        }
		element.onBuilt();
		return screenClass.cast(element);
	}
	   
	private static ScreenBase createFromEnum(Screens sc, ScreenDefinition def, ArrayList<Object> appData) 
	{
		try 
		{
			Constructor<? extends ScreenBase> ctor = sc.screenClass.getConstructor(ArrayList.class);
			ScreenBase obj = ctor.newInstance(appData);
			obj.info = sc;
			return obj;
		} catch (Exception e) {
			throw new IllegalStateException("Failed to create screen: " + sc.type, e);
		}
	}
}
