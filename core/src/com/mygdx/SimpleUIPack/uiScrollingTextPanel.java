package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Json;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiScrollingTextPanelDef;

public class uiScrollingTextPanel extends uiLabelPanel
{
	private Rectangle viewport = new Rectangle();
	private uiButton Up, Down;
	private uiSlider Slider;
	private int viewing = 0;
    private FileHandle file;

	public uiScrollingTextPanel(Rectangle r, ArrayList<Object> data)
	{
		super(r, data);
		this.type = ui.ScrollingTextPanel;
		viewport.set(r);
		Up = new uiButton(viewport.width+26, viewport.height-36, 24,24,"▲",true,data);
		Down = new uiButton(viewport.width+26, 12, 24,24,"▼",true,data);
		float SliderHeight = Up.VRect.y-Down.VRect.y-Down.VRect.height+12;
		Slider = new uiSlider(viewport.width+26, SliderHeight, 0, linesList.size()+10, SliderHeight, data);
		Slider.startMin();
		Slider.setInverse(true);
		subs.add(Up);
		subs.add(Down);
		subs.add(Slider);
		
	}
	
	public uiScrollingTextPanel(float x, float y, float w, float h, String text, ArrayList<Object> data)
	{
		super(x, y, w, h, text, data);
		this.type = ui.ScrollingTextPanel;
		Up = new uiButton(VRect.getX()+VRect.getWidth()+16,VRect.getY()+VRect.getHeight()-11,24,24,"▲",true,data);
		Down = new uiButton(VRect.getX()+VRect.getWidth()+16,VRect.getY()+12,24,24,"▼",true,data);
		Slider = new uiSlider(Up.getX()+12, Up.getY()-36, 0,linesList.size()+10, Up.VRect.y-Down.VRect.y+Down.VRect.height, data);
		Slider.startMin();
		subs.add(Up);
		subs.add(Down);
		subs.add(Slider);
	}
	
	@Override
	public void draw()
	{	
		MainApp g;
		OrthographicCamera cam;
		if(Parent!=null)
		{
			g = (MainApp) Parent.GetApp()[0];
			cam = (OrthographicCamera) Parent.GetApp()[1];
			uiColor = Parent.getUiColor();
		}
		else
		{
			g = getMainApp();
			cam = getCamera();
			uiColor = getUiColor();
		}
		
		
		font.setColor(textColor);
		
		g.shape.setProjectionMatrix(cam.combined);
		if(getBordered()) 
		{
		    g.shape.begin(ShapeType.Line);
		    g.shape.setColor(uiColor);
		    Gdx.gl.glLineWidth(1);
		    g.shape.rect(viewport);
		    g.shape.end();
		}

		g.batch.setProjectionMatrix(cam.combined);
		g.batch.begin();
		font.getData().setScale(fontScale, fontScale);
		font.setColor(textColor);

		int offset = 0;
		Rectangle temp = new Rectangle();
		for (String s : linesList) 
		{
		    layout.setText(font, s);
		    // Calculate Y based on viewing offset
		    float lineY = (VRect.y + VRect.height) - (offset - viewing) * layout.height * 1.2f;
		    temp.set(VRect.x + 4, lineY-1, layout.width, layout.height + 2);

		    if (viewport.contains(temp)) 
		    {
		        font.draw(g.batch, s, temp.x, temp.y);
		    }
		    offset++;
		}
		font.getData().setScale(1f, 1f);
		g.batch.end();
		for(uiBase b : subs)
		{
			b.type.uiClass.cast(b).draw();
		}
		if(Up.clicked)
		{
			scrollUp();
		}
		if(Down.clicked)
		{
			scrollDown();
		}
		if(Slider.clicked)
		{
			sliderFunc();
		}
		font.setColor(uiColor);
		//System.out.println(viewing);
	}
	
	public void scrollUp()
	{
		
		if(viewing>=0)
		{
			viewing--;
			Rectangle rect = getVRect();
			rect.y = viewport.y+getLayout().height*viewing;
			Slider.setValue(viewing);
		}
		
	}


	public void scrollDown()
	{

		if(viewing<=linesList.size()+10)
		{
			viewing++;
			Rectangle rect = getVRect();
			rect.y = viewport.y+getLayout().height*viewing;
			Slider.setValue(viewing);
		}
	}
	
	public void sliderFunc()
	{
		int SV = (int) Slider.getValue();
		Rectangle rect = getVRect();
		
		if(SV>0)
		{
			if(SV<=linesList.size())
			{
				viewing = SV;
			}
			else
			{
				viewing = linesList.size()+10;
			}
		}
		else
		{
			viewing = 0;
		}
		
		rect.y = viewport.y+getLayout().height*viewing-getLayout().height;
	}

	public void setViewing(int v)
	{
		viewing = v;
	}
	
	@Override
	public void updateSubs(Rectangle r)
	{
		Up.initVRect(new Rectangle(r.x+Up.VRect.x, r.y+Up.VRect.y, Up.VRect.width, Up.VRect.height));
		Down.VRect = new Rectangle(r.x+Down.VRect.x, r.y+Down.VRect.y, Down.VRect.width, Down.VRect.height);
		Slider.initMoveBounds(r.x+Slider.VRect.x, r.y+Slider.VRect.y);
		viewport.set(VRect);
	}
	
	@Override
	public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
	{
		boolean rb = false;
		if(button==Buttons.LEFT)
		{
			for(uiBase s : subs)
			{
				rb = s.type.uiClass.cast(s).uiClickCheck(x, y, ip, button);
				if(rb)
				{
					if(!ip.clickedContains(s))
					{
						ip.addClickedElement(s);
					}
				}
			}
			
			if(super.contains(x,y))
			{
				this.setClicked(true);
				rb = true;
			}
		}
		return rb;
	}

	public FileHandle getFile()
	{
		return file;
	}

	public void setFile(FileHandle file)
	{
		this.file = file;
	}

	public void parseTextFromFile(String fn)
	{
		file = Gdx.files.internal(fn);
		setLabelAndLayout(file.readString());
		if (Slider != null) 
		{
	        Slider.setMax(Math.max(0, linesList.size() - 1));
	    }
	}

	@Override
	public void configure(uiBaseDefinition def)
	{
		uiScrollingTextPanelDef d = (uiScrollingTextPanelDef) def;
		uiScrollingTextPanel e = this;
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
