package Main.ApothecaryGuide.SimpleUIPack;

import Main.ApothecaryGuide.uiLifeTree;

public enum ui
{
	AnimatedBackground("uiAnimatedBackground",-2,uiAnimatedBackground.class),
	Base("uiBase", -1, uiBase.class),
	Panel("uiPanel", 0, uiPanel.class),
	Button("uiButton", 1, uiButton.class),
	ColorablePanel("uiColorablePanel", 2, uiColorablePanel.class),
	LabelPanel("uiLabelPanel", 3, uiLabelPanel.class),
	Slider("uiSlider", 4, uiSlider.class),
	SnapSlider("uiSnapSlider",5, uiSnapSlider.class),
	Checkbox("uiCheckbox",6, uiCheckbox.class),
	TextField("uiTextField", 7, uiTextField.class),
	DropDown("uiDropDown", 8, uiDropDown.class),
	ScrollPanel("uiScrollPanel", 9, uiScrollPanel.class),
	TabbedPanel("uiTabbedPanel", 10,uiTabbedPanel.class),
	NumberField("uiNumberField", 11 ,uiNumberField.class),
	DrawPanel("uiDrawPanel", 12, uiDrawPanel.class),
	ScrollingTextPanel("uiScrollingTextPanel", 13, uiScrollingTextPanel.class),
	ColorPicker("uiColorPicker", 14, uiColorPicker.class),
	Slider2D("uiSlider2D",15,uiSlider2D.class),
	LinkButton("uiLink",16,uiLinkButton.class),
	Picture("uiPicture",17,uiPicture.class),
	PictureViewer("uiPictureViewer",18,uiPictureViewer.class),
	LifeTree("uiLifeTree",19,uiLifeTree.class);

	public final int num;
	public final String name;
	public final Class<? extends uiBase> uiClass;
	
	ui(String t, int value, Class<? extends uiBase> ui)
	{
		this.num = value;
		this.name = t;
		this.uiClass = ui;
	}
	
	public static int getValueByStr(String t)
	{
		int r = 0;
		for(ui v : ui.values())
		{
			if(v.name.equals(t))
			{
				r = v.num;
			}
		}
		return r;
	}
	
	public static String getNameByNum(int n)
	{
		String r = "";
		for(ui v : ui.values())
		{
			if(v.num==n)
			{
				r = v.name;
			}
		}
		return r;
	}
	
	public static ui fromName(String typeName) 
	{
	    for (ui v : ui.values()) {
	        if (v.name.equalsIgnoreCase(typeName)) 
	        {
	            return v;
	        }
	    }
	    return ui.Base; // default fallback
	}
}
