package Main.ApothecaryGuide.SimpleUIPack;

import com.badlogic.gdx.math.Rectangle;

public class RectangleParsable extends Rectangle
{
	static DynamicParser DP = new DynamicParser();
	public String xs, ys, ws, hs;
	float w, h;
	
	public RectangleParsable()
	{
		super();
	}
	
	public RectangleParsable(float x, float y, float w, float h)
	{
		super(x,y,w,h);
		this.w = w;
		this.h = h;
	}
	
	public RectangleParsable(String x, String y, String w, String h)
	{
	    // Initialize super with parsed values, passing width/height context
	    super();
	    this.width = DP.parseString(w, 0, 0,0,0);
	    this.height = DP.parseString(h, 0, 0,0,0);
	    this.x = DP.parseString(x, this.width, this.height,0,0);
	    this.y = DP.parseString(y, this.width, this.height,0,0);
	    
	    this.xs = x;
	    this.ys = y;
	    this.ws = w;
	    this.hs = h;
	}
}
