package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiPictureViewerDef;

public class uiPictureViewer extends uiPicture
{
	private boolean rightClicked = false;
    private float zoom = 1f;
    private float viewX = 0f;
    private float viewY = 0f;
    private uiSlider xSlider, ySlider;

    public uiPictureViewer(Rectangle r, ArrayList<Object> data)
    {
        super(r, data);
        updateViewRegion();
		xSlider = new uiSlider( 0, -32, (int) -r.width, (int) r.width, r.width, data);
		ySlider = new uiSlider( -32, 0, (int) -r.height, (int) r.height, r.height, data);
		ySlider.setValueInv(true);
		xSlider.horizontal();
		xSlider.setValue(0);
		
		subs.add(xSlider);
		subs.add(ySlider);
    }

    @Override
    public void draw()
    {

    	if(clicked)
    	{
    		System.out.println("zoom");
    		zoomIn(0.25f);
    		//xSlider.updateMinMax(-VRect.width*zoom*2,VRect.width*zoom*2);
    		setClicked(false);
    	}
    	if(rightClicked)
    	{
    		zoomOut(0.25f);
    		setRightClicked(false);
    	}
    	if(xSlider.clicked||ySlider.clicked)
    	{
    		System.out.println(xSlider.value+", "+ySlider.value);
    		pan(xSlider.value,ySlider.value);
    	}
        // Update region before drawing
        updateViewRegion();

        // Draw only the visible slice of the texture


        super.draw();
    }

    private void updateViewRegion()
    {
        if (picture == null) return;

        int texW = picture.getWidth();
        int texH = picture.getHeight();

        // Compute how much of the texture should be visible at this zoom level
        if (zoom < 1f)
        {
            // when zoomed out, show entire image scaled
            textureReg.setRegion(0, 0, texW, texH);
            return;
        }
        
        int regionW = (int) (texW / zoom);
        int regionH = (int) (texH / zoom);

        // Clamp the viewing window to stay inside the texture
        viewX = MathUtils.clamp(viewX, 0, texW - regionW);
        viewY = MathUtils.clamp(viewY, 0, texH - regionH);

        // Create or update the subregion representing the visible part
        if (textureReg == null)
        	textureReg = new TextureRegion(picture, (int)viewX, (int)viewY, regionW, regionH);
        else
        	textureReg.setRegion((int)viewX, (int)viewY, regionW, regionH);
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
						System.out.println("\tClick: trace, "+sb+" inside "+this+" (printed from uiPictureViewer.class)");
					}
				}
			}
		}
		if(super.contains(x,y))
		{
			if(button==Buttons.LEFT)
			{
				setClicked(true);
			}
			else if(button==Buttons.RIGHT)
			{
				setRightClicked(true);
			}
			rb = true;
		}
		return rb;
	}
    // --- Controls ---
    public void zoomIn(float factor)
    {
        zoom = Math.min(zoom + factor, 10f);
    }

    public void zoomOut(float factor)
    {
        zoom = Math.max(zoom - factor, 0.1f);
    }

    public void pan(float dx, float dy)
    {
        // Note: dy is flipped because LibGDX’s Y grows upward
        viewX = dx * zoom;
        viewY = dy * zoom;
    }

    public float getZoom() { return zoom; }
    public float getViewX() { return viewX; }
    public float getViewY() { return viewY; }

	public boolean isRightClicked() 
	{
		return rightClicked;
	}

	public void setRightClicked(boolean rightClicked) 
	{
		this.rightClicked = rightClicked;
	}
	@Override
	public void configure(uiBaseDefinition def)
	{
		uiPictureViewerDef d = (uiPictureViewerDef) def;
		uiPictureViewer e = this;
		
		if(d.picture!=null)
		{
			e.setPicture(d.picture);
		}
	}
}

