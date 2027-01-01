package Main.ApothecaryGuide.SimpleUIPack;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class DynamicParser
{
	public float parseString(String expr, float ownW, float ownH, float parentW, float parentH) 
	{
	    try 
	    {
	        Map<String, Double> vars = new HashMap<>();
	        // Existing Screen Context
	        vars.put("resWidth", (double) Gdx.graphics.getWidth());
	        vars.put("resHeight", (double) Gdx.graphics.getHeight());
	        
	        // Context for the object itself
	        vars.put("selfWidth", (double) ownW);
	        vars.put("selfHeight", (double) ownH);
	        
	        // New: Context for the parent container
	        vars.put("parWidth", (double) parentW);
	        vars.put("parHeight", (double) parentH);

	        Expression exp = new ExpressionBuilder(expr).variables(vars.keySet()).build();
	        vars.forEach(exp::setVariable);

	        return (float) exp.evaluate();
	    } catch (Exception e) {
	        try 
	        {
	            return Float.parseFloat(expr);
	        } catch (NumberFormatException ex) {
	            return 0f;
	        }
	    }
	}
	
	Rectangle parseRectangle(String xs, String ys, String ws, String hs)
	{
	    float w = parseString(ws, 0, 0,0,0); 
	    float h = parseString(hs, 0, 0,0,0);
	    float x = parseString(xs, w, h,0,0);
	    float y = parseString(ys, w, h,0,0);
	    return new Rectangle(x, y, w, h);
	}
	
	Color parseColorFromHex(String hex)
	{
		return Color.valueOf(hex);
	}
}
