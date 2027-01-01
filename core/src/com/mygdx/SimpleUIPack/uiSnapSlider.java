package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

public class uiSnapSlider extends uiSlider
{

	public uiSnapSlider(float x, float y, int min, int max, ArrayList<Object> data)
	{
		super(x, y, min, max, data);
		this.type = ui.SnapSlider;
	}
	
	public uiSnapSlider(float x, float y, int min, int max, float l, ArrayList<Object> data)
	{
		super(x, y, min, max, l, data);
		this.type = ui.SnapSlider;
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		
	}

}
