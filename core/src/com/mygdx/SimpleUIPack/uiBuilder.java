package com.mygdx.SimpleUIPack;

import java.lang.reflect.Constructor;
import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

import com.mygdx.SimpleUIPack.JSONDefinitions.*;


/*
 * need tons of work,
 * each ui element still needs it's instance function made.
 * some definitions still need made, and lots to document :).
 */
public class uiBuilder
{
	private static boolean instanceFound = false;
	private static DynamicParser DP = new DynamicParser();
	public static uiBase buildUI(uiBaseDefinition def, ArrayList<Object> appData) 
	{
		ui type = ui.fromName(def.type);
		uiBase element = createUIFromEnum(type, def, appData);
		
		element.def = def;
		element.id = def.id;
		type.uiClass.cast(element).configure(def);
		
		//instanceCheck(def, element, appData);
		return element;
	}
	   
	private static uiBase createUIFromEnum(ui type, uiBaseDefinition def, ArrayList<Object> appData) 
	{

		Rectangle rect = new Rectangle();
		if(def.VRect.xs!=null||def.VRect.ys!=null||def.VRect.ws!=null||def.VRect.hs!=null)
		{
			rect = new RectangleParsable(def.VRect.xs, def.VRect.ys, def.VRect.ws, def.VRect.hs);
		}
		else if(def.VRect.x!=0||def.VRect.y!=0||def.VRect.w!=0||def.VRect.h!=0)
		{
			rect = new Rectangle(def.VRect.x, def.VRect.y, def.VRect.w, def.VRect.h);
		}
		else
		{
			rect = new Rectangle(0,0,0,0);
		}
		
		try 
		{
			Constructor<? extends uiBase> ctor = type.uiClass.getConstructor(Rectangle.class, ArrayList.class);
			uiBase obj = ctor.newInstance((Rectangle) rect, appData);
			obj.type = type;
			return obj;
		} catch (Exception e) {
			
			e.printStackTrace();
			System.err.println("Failed to create UI type: " + type + " (" + type.uiClass.getSimpleName() + ")");
			return new uiBase(rect, appData);
		}
		
	}
	
	private static void instanceCheck(uiBaseDefinition def, uiBase element, ArrayList<Object> appData)
	{
		animatedBackgroundInstance(def,element,appData);
		buttonInstance(def,element);
		panelInstance(def,element);
		tabbedPanelInstance(def,element,appData);
		checkboxInstance(def,element);
		textFieldInstance(def,element);
		numberFieldInstance(def,element);
		sliderInstance(def,element);
		slider2DInstance(def,element);
		scrollPanelInstance(def,element);
		dropDownInstance(def,element);
		drawPanelInstance(def,element);
		colorablePanelInstance(def,element);
		colorPickerInstance(def,element);
		labelPanelInstance(def,element);
		scrollingTextPanelInstance(def,element);
		pictureInstance(def,element);
		pictureViewerInstance(def,element);
	}
	
	private static void animatedBackgroundInstance(uiBaseDefinition def, uiBase element, ArrayList<Object> appData)
	{
		if(def instanceof uiAnimatedBackgroundDef && element instanceof uiAnimatedBackground)
		{
			uiAnimatedBackgroundDef d = (uiAnimatedBackgroundDef) def;
			uiAnimatedBackground e = (uiAnimatedBackground) element;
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
	
	private static void panelInstance(uiBaseDefinition def, uiBase element)
	{
		if((def instanceof uiPanelDef && element instanceof uiPanel))
		{
			uiPanelDef b = (uiPanelDef) def;
			uiPanel p = (uiPanel) element;
			if(b.focusable) {p.setFocusable(b.focusable);}
			if(b.bordered)	{p.setBordered(b.bordered);}
		}
	}
	
	private static void buttonInstance(uiBaseDefinition def, uiBase element)
	{
		if((def instanceof uiButtonDef && element instanceof uiButton))
		{
			uiButtonDef d = (uiButtonDef) def;
			uiButton b = (uiButton) element;
			b.setFocusable(true);
			b.setBordered(d.bordered);
			if(d.label!=null) {b.setLabel(d.label);}
			if(d.action!=null)
			{
				b.setAction(d.action);
			}
		}
	}
	
	private static void checkboxInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiCheckboxDef && element instanceof uiCheckbox)
		{
			uiCheckboxDef d = (uiCheckboxDef) def;
			uiCheckbox e = (uiCheckbox) element;
			if(d.text!=null)
			{
				e.setText(d.text);
			}
		}
	}
	
	private static void textFieldInstance(uiBaseDefinition def, uiBase element)
	{
		if((def instanceof uiTextFieldDef && element instanceof uiTextField))
		{
			uiTextFieldDef d = (uiTextFieldDef) def;
			uiTextField e = (uiTextField) element;
			e.setSet(d.set);
			if(d.initLabel!=null)
			{
				e.setLabel(d.initLabel);
			}
		}
	}
	
	private static void numberFieldInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiNumberFieldDef && element instanceof uiNumberField)
		{
			uiNumberFieldDef d = (uiNumberFieldDef) def;
			uiNumberField e = (uiNumberField) element;
			if(d.initLabel!=0)
			{
				e.setLabel(d.initLabel);
			}
		}
	}
	
	private static void sliderInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiSliderDef && element instanceof uiSlider)
		{
			uiSliderDef d = (uiSliderDef) def;
			uiSlider e = (uiSlider) element;
			if(d.min!=0)
			{
				
			}
			if(d.max!=0)
			{
				
			}
			if(d.startLoc!=0)
			{
				
			}
			if(d.value!=0)
			{
				
			}
			if(d.length!=0)
			{
				
			}
			if(d.moveBounds!=null)
			{
				Rectangle rect = new Rectangle(d.moveBounds.x, d.moveBounds.y, d.moveBounds.width, d.moveBounds.height);
			}
			e.setInverse(d.inverse);
		}
	}
	
	private static void slider2DInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiSlider2DDef && element instanceof uiSlider2D)
		{
			uiSlider2DDef d = (uiSlider2DDef) def;
			uiSlider2D e = (uiSlider2D) element;
			if(d.length2!=0)
			{
				e.setLength2(d.length2);
			}
		}
	}
	
	private static void scrollPanelInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiScrollPanelDef && element instanceof uiScrollPanel)
		{
			uiScrollPanelDef d = (uiScrollPanelDef) def;
			uiScrollPanel e = (uiScrollPanel) element;
			e.setFocusable(true);
		}
	}
	
	private static void dropDownInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiDropDownDef && element instanceof uiDropDown)
		{
			uiDropDownDef d = (uiDropDownDef) def;
			uiDropDown e = (uiDropDown) element;
			if(d.opened||!d.opened)
			{
				e.setOpened(d.opened);
			}
			if(d.selected!=0)
			{
				e.setSelected(d.selected);
			}
			if(d.options.length!=0)
			{
				e.initOptions(d.options);
			}
		}
	}
	
	private static void tabbedPanelInstance(uiBaseDefinition def, uiBase element, ArrayList<Object> appData)
	{
		if(def instanceof uiTabbedPanelDef && element instanceof uiTabbedPanel)
		{
			uiTabbedPanelDef d = (uiTabbedPanelDef) def;
			uiTabbedPanel e = (uiTabbedPanel) element;
			e.setBordered(d.bordered);
			if(d.Selected!=0)
			{
				e.setSelected(d.Selected);
			}
			
			if(d.options!=null)
			{
				e.addTabs(d.options);
			}
			
			if (d.subsubs != null)
			{
				for (uiTabDef tabDef : d.subsubs)
				{
					for(uiBaseDefinition subsubDef : tabDef.tabsubs)
					{
						uiBase child = buildUI(subsubDef, appData);
						e.addElementToTab(child,tabDef.tab);
						
					}
				}
			}
		}
	}
	
	//skipped for now
	private static void drawPanelInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiDrawPanelDef && element instanceof uiDrawPanel)
		{
			uiDrawPanelDef d = (uiDrawPanelDef) def;
			uiDrawPanel e = (uiDrawPanel) element;
		}
	}
	
	
	private static void colorablePanelInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiColorablePanelDef && element instanceof uiColorablePanel)
		{
			uiColorablePanelDef d = (uiColorablePanelDef) def;
			uiColorablePanel e = (uiColorablePanel) element;
			if(d.background!=null)
			{
				e.setBackground(d.background);
			}
			e.setColored(d.colored);
		}
	}
	
	private static void colorPickerInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiColorPickerDef && element instanceof uiColorPicker)
		{
			uiColorPickerDef d = (uiColorPickerDef) def;
			uiColorPicker e = (uiColorPicker) element;
			e.setFocusable(true);
		}
	}
	
	private static void labelPanelInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiLabelPanelDef && element instanceof uiLabelPanel)
		{
			uiLabelPanelDef d = (uiLabelPanelDef) def;
			uiLabelPanel e = (uiLabelPanel) element;
			if(d.label!=null)
			{
				e.setLabelAndLayout(d.label);
			}
			if(d.fontScale!=0)
			{
				e.setFontScale(d.fontScale);
			}
			if(d.textColor!=null)
			{
				Color tempColor = Color.valueOf(d.textColor);
				e.setTextColor(tempColor);
			}
		}
	}
	
	
	private static void scrollingTextPanelInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiScrollingTextPanelDef && element instanceof uiScrollingTextPanel)
		{
			uiScrollingTextPanelDef d = (uiScrollingTextPanelDef) def;
			uiScrollingTextPanel e = (uiScrollingTextPanel) element;
			if(d.viewing!=0)
			{
				e.setViewing(d.viewing);
			}
			if(d.fileName!=null)
			{
				e.parseTextFromFile(d.fileName);
			}
			if(d.bordered)
			{
				e.setBordered(d.bordered);
			}
			e.setFocusable(true);
		}
	}
	
	private static void pictureInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiPictureDef && element instanceof uiPicture)
		{
			uiPictureDef d = (uiPictureDef) def;
			uiPicture e = (uiPicture) element;
			
			if(d.picture!=null)
			{
				e.setPicture(d.picture);
			}
		}
	}
	
	private static void pictureViewerInstance(uiBaseDefinition def, uiBase element)
	{
		if(def instanceof uiPictureViewerDef && element instanceof uiPictureViewer)
		{
			//System.out.println("\tPICTURE: "+element);
			uiPictureViewerDef d = (uiPictureViewerDef) def;
			uiPictureViewer e = (uiPictureViewer) element;
			
			if(d.picture!=null)
			{
				e.setPicture(d.picture);
			}
		}
	}
}
