package Main.ApothecaryGuide.SimpleUIPack;

import com.badlogic.gdx.graphics.Color;

public class ParsableColor extends Color
{
	static DynamicParser DP = new DynamicParser();
	public ParsableColor()
	{
		super();
	}
	
	public ParsableColor(String hex)
	{
		super(DP.parseColorFromHex(hex));
	}
}
