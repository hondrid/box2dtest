package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiScrollPanelDef;

public class uiScrollPanel extends uiLabelPanel
{
    private uiSlider Slider;
    private uiButton Up, Down;
    private int Selected = -1, count = 0, viewing = 0;
    private byte layoutType = 0;

    private Rectangle viewport = new Rectangle();
    private Rectangle scissorBounds = new Rectangle();

    public uiScrollPanel(Rectangle r, ArrayList<Object> data)
    {
        super(r, data);
        this.type = ui.ScrollPanel; 
        
        viewport.set(VRect);

        Up = new uiButton(viewport.width + 16, VRect.getY() + VRect.getHeight() - 11, 24, 24, "▲", true, data);
        Down = new uiButton(viewport.width + 16, VRect.getY() + 12, 24, 24, "▼", true, data);
        Slider = new uiSlider(viewport.width + 16, 0, 0, (int) (VRect.height / 8), data); 
        Slider.setInverse(true);
        Slider.startMin(); 
        
        subs.add(Up); 
        subs.add(Down);
        subs.add(Slider);
        setFocusable(true);
    }

    @Override
    public void draw()
    {
        MainApp g = (!AppSet) ? (MainApp) super.GetApp()[0] : getMainApp();
        OrthographicCamera cam = (!AppSet) ? (OrthographicCamera) super.GetApp()[1] : getCamera();
        font = (!AppSet) ? g.getFont() : font;

        if (Up.getClicked()) 
        {
            scrollUp();
            Up.setClicked(false); 
        }
        if (Down.getClicked())
        {
            scrollDown();
            Down.setClicked(false);
        }
        if (Slider.getClicked())
        {
            setViewing((int) Slider.getValue());
        }
        else
        {
            Slider.setValue(viewing);
        }

        // 2. Render Panel Outer Frame
        if (bordered)
        {
            g.shape.setProjectionMatrix(cam.combined);
            g.shape.begin(ShapeType.Line);
                Gdx.gl.glLineWidth(2);
                g.shape.setColor(uiColor);
                g.shape.rect(VRect.getX(), VRect.getY(), VRect.getWidth(), VRect.getHeight());
            g.shape.end();
        }

        // 3. Render Scissored Content (Indices 3+)
        ScissorStack.calculateScissors(cam, g.batch.getTransformMatrix(), viewport, scissorBounds);
        if (ScissorStack.pushScissors(scissorBounds))
        {
            for (int i = 3; i < subs.size(); i++)
            {
                uiBase b = subs.get(i);
                
                if (b.getClicked())
                {
                    setSelected(i);
                }
                
                b.type.uiClass.cast(b).draw();
            }
            g.batch.flush();
            ScissorStack.popScissors();
        }

        // 4. Render Sidebar Navigation Controls (Unclipped)
        Up.draw();
        Down.draw();
        Slider.draw();
    }

    @Override
    public void add(uiBase ele)
    {
        ele.setParent(this);
        subs.add(ele);
        count++;
        Slider.setMax(Math.max(0, count - 1));
        recalculatePositions();
    }

    public void recalculatePositions()
    {
        float startY = VRect.y + VRect.height;
        for (int i = 3; i < subs.size(); i++)
        {
            uiBase b = subs.get(i);
            int itemIndex = i - 3;
            
            // Standardize vertical item positioning based on item height + padding
            float baseY = startY - (itemIndex + 1) * (b.VRect.height + 4);
            
            b.VRect.x = VRect.x + 4;
            b.VRect.y = baseY + (viewing * (b.VRect.height + 4));
        }
    }

    public void updateSubs(Rectangle newRect)
    {
        VRect.set(newRect);
        viewport.set(VRect);

        Up.initVRect(new Rectangle(newRect.x + VRect.width - Up.VRect.width / 2, newRect.y + VRect.height / 2 - Up.VRect.height / 2, Up.VRect.width, Up.VRect.height));
        Down.initVRect(new Rectangle(newRect.x + VRect.width - Down.VRect.width / 2, newRect.y - VRect.height / 2 + Down.VRect.height / 2, Down.VRect.width, Down.VRect.height));
        Slider.initMoveBounds(newRect.x + VRect.width - Slider.VRect.width, newRect.y - VRect.height / 2 - Up.VRect.height / 2 - 4);
        Slider.setLength(VRect.height - Down.VRect.height - Up.VRect.height);
        Slider.setMax(Math.max(0, count - 1));

        recalculatePositions();
    }

    public void setViewing(int v)
    {
        this.viewing = Math.max(0, Math.min(v, count - 1));
        recalculatePositions();
    }

    public void scrollUp()
    {
        setViewing(viewing - 1);
    }

    public void scrollDown()
    {
        setViewing(viewing + 1);
    }

    public void setSelected(int s)
    {
        Selected = (s <= -1) ? -1 : s;
    }

    public uiButton getUpButton() { return Up; }
    public uiButton getDownButton() { return Down; }
    public int getViewing() { return viewing; }
    public int getSelected() { return Selected; }

    public void clear()
    {
        count = 0;
        Selected = -1;
        viewing = 0;
        if (subs.size() > 3)
        {
            subs.subList(3, subs.size()).clear();
        }
    }

    public void reset()
    {
        viewing = 0;
        Selected = 0;
        recalculatePositions();
    }

    public byte getLayoutType() { return layoutType; }
    public void setLayoutType(byte lT) { this.layoutType = lT; }

    @Override
    public boolean uiClickCheck(float x, float y, InputProcessorBase ip, int button)
    {
        boolean rb = false;
        
        // 1. Check controls first (Up, Down, Slider)
        for (int i = 0; i < 3; i++)
        {
            uiBase b = subs.get(i);
            if (button == Buttons.LEFT)
            {
                rb = b.type.uiClass.cast(b).uiClickCheck(x, y, ip, button);
                if (rb) return true;
            }
        }

        // 2. Only allow clicks on content items if within the viewport
        if (viewport.contains(x, y))
        {
            for (int i = 3; i < subs.size(); i++)
            {
                uiBase b = subs.get(i);
                if (button == Buttons.LEFT)
                {
                    rb = b.type.uiClass.cast(b).uiClickCheck(x, y, ip, button);
                    if (rb) return true;
                }
            }
        }
        return rb;
    }

    @Override
    public void configure(uiBaseDefinition def)
    {
        uiScrollPanelDef d = (uiScrollPanelDef) def;
        uiScrollPanel e = this;
        e.setFocusable(true);
    }
}