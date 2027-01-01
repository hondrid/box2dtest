package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiColorPickerDef;


//sliders need fixing
public class uiColorPicker extends uiPanel
{
	private boolean first = true;
	private uiButton select;
	private uiSlider hueSlider; 
	private uiSlider2D picker;
	private uiColorablePanel choice;
	private uiNumberField Red, Green, Blue;
	private TexturePixmapHandler pmh;
	private Color c = new Color(1,1,1,1);
	
	public uiColorPicker(Rectangle r, ArrayList<Object> data)
	{
		this(r.x, r.y, data);
	}
	
	public uiColorPicker(float x, float y, ArrayList<Object> data)
	{
		super(new Rectangle(x,y,256,256),data);
		this.type = ui.ColorPicker;
		select = new uiButton(-82,-166,164,32,"Select Color",true,data);
		setFocusable(true);
		setDraggable(true);
		
		Red = new uiNumberField(96, 64, 0,0,255,data);
		Green = new uiNumberField(96, 0, 0,0,255,data);
		Blue = new uiNumberField(96, -64, 0,0,255,data);
		
		hueSlider = new uiSlider(-164,-124,0,360,255,data);
		picker = new uiSlider2D(-128,-128,0,1,255,255,data);
		choice = new uiColorablePanel(128,-128,64,32,data);
		choice.setBordered(true);

		pmh = new TexturePixmapHandler();
		pmh.newUIPixmap(x, y);
		pmh.setRotation(90);
		
		add(select);
		add(hueSlider);
		add(picker);
		add(choice);
		add(Red);
		add(Green);
		add(Blue);
		
		//hueSlider.vertical();
		//hueSlider.startMid();
		//picker.startMax();
	}

	@Override
	public void draw()
	{
		MainApp g = getMainApp();
		OrthographicCamera cam = getCamera();
		float curHue = hueSlider.getValue();

		for(int i = 0; i<256; i++)
		{
			for(int j = 0; j<256; j++)
			{
				pmh.drawPixel(i,j,c.fromHsv(curHue,i/255f,j/255f));
			}
		}
		
		choice.setBackground(c.fromHsv(curHue,picker.getValue(),picker.getValue2()));
		if(Red.clicked||Green.clicked||Blue.clicked)
		{
			c.set(Red.getCurValue()/255f,Green.getCurValue()/255f,Blue.getCurValue()/255f,1f);
			if(hueSlider.getValue()!=c.toHsv(HSV)[0])
			{
				hueSlider.setValue(c.toHsv(HSV)[0]);
			}
			if(picker.getValue()!=c.toHsv(HSV)[2]||picker.getValue2()!=c.toHsv(HSV)[1])
			{
				picker.setValues(c.toHsv(HSV)[2],c.toHsv(HSV)[1]);
			}
		}
		if(picker.clicked||hueSlider.clicked)
		{
			Color ct = choice.getBackground();
			Red.setCurValue((int) (ct.r*255f));
			Green.setCurValue((int) (ct.g*255f));
			Blue.setCurValue((int) (ct.b*255f));
		}
		
		if(select.clicked)
		{
			Color newUIColor = new Color(choice.getBackground());
			g.setUiColor(newUIColor);
			for(uiBase b : subs)
			{
				b.setUiColor(newUIColor);
			}
			select.setClicked(false);
		}
		
		g.batch.begin();
			Rectangle bounds = picker.getMoveBounds();
			pmh.draw(g.batch, bounds);
		g.batch.end();
		
		for(uiBase b : subs)
		{
			b.type.uiClass.cast(b).draw();
		}
	}
	
	@Override
	public void add(uiBase ele)
	{
		if(debug)
		{
			System.out.println(ele+" added to " + this+" on "+getParentScreen());
		}
		
		ele.VRect = new Rectangle( VRect.x+ele.VRect.x, VRect.y+ele.VRect.y, ele.VRect.width, ele.VRect.height);
		
		if(ele.type==ui.LabelPanel)
		{
			((uiLabelPanel)ele).rewrap();
		}
		
		subs.add(ele);
		ele.setParent(this);
	}
	
	@Override
	public void updateSubs(Rectangle r)
	{
		
		for(uiBase b : subs)
		{
			Rectangle temp = new Rectangle(r.x+b.VRect.x, r.y+b.VRect.y ,b.VRect.width, b.VRect.height);
			if(b.type!=ui.NumberField)
			{
				if(b.type==ui.Slider)
				{
					((uiSlider)b).initMoveBounds(temp.x, temp.y);
				}
				else if(b.type==ui.Slider2D)
				{
					((uiSlider2D)b).initMoveBounds(temp.x, temp.y);
				}
				else
				{
					b.initVRect(temp);
				}
			}
			else
			{
				((uiNumberField)b).updateSubs(r);
			}
		}
		pmh.setXY(r.x, r.y);
	}
	@Override
	public boolean contains(float x, float y)
	{
		boolean rb = false;
		for(uiBase s : subs)
		{
			rb = s.contains(x, y);
			if(rb)
			{
				//System.out.println(this.VRect);
			}
		}
		return rb;
	}
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(button==Buttons.LEFT)
		{
			for(uiBase sb : subs)
			{
				rb = sb.type.uiClass.cast(sb).uiClickCheck(x, y, ip, button);
				if(rb)
				{
					if(!ip.clickedContains(sb))
					{
						ip.addClickedElement(sb);
					}
					if(debug)
					{
						System.out.println("\tClick: trace, "+sb+" inside "+this+" (printed from uiColorPicker.class)");
				
					}
				}
			}
		}
		return rb;
	}
	
	public float RGBtoHue(float r, float g, float b)
	{
		if(r>1)
		{
			r = r/255;
		}
		if(g>1)
		{
			g = g/255;
		}
		if(b>1)
		{
			b = b/255;
		}
		float max_val = Math.max(Math.max(r,g),b);
		float min_val = Math.min(Math.min(r,g), b);
		float diff = max_val - min_val;
		float h = 0;
	    if(max_val == min_val)
	    {
	        h = 0;
	    }
	    else if(max_val == r)
	    {
	        h = (60 * ((g-b)/diff) + 360) % 360;
	    }
	    else if (max_val == g)
	    {
	        h = (60 * ((b-r)/diff) + 120) % 360;
	    }
	    else if( max_val == b)
	    {
	        h = (60 * ((r-g)/diff) + 240) % 360;
	    }

	    return h;
	}
	
	public void setColor(int r, int g, int b)
	{
		c = new Color(r/255f,g/255f,b/255f,1);
		hueSlider.setValue(c.toHsv(HSV)[0]);
		picker.setValue(c.toHsv(HSV)[1]);
		picker.setValue2(c.toHsv(HSV)[2]);
	}
	
	@Override
	public boolean unclick()
	{
		boolean rb = true;
		for(uiBase b : subs)
		{
			if(b.type!=ui.NumberField)
			{
				rb = b.unclick();
				setClicked(rb);
			}
			else
			{
				rb = ((uiNumberField)b).unclick();
			}
		}
		return rb;
	}
	
	public Color getColor()
	{
		return c.cpy();
	}
	
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiColorPickerDef d = (uiColorPickerDef) def;
		uiColorPicker e = this;
		e.setFocusable(true);
	}
}
