package Main.ApothecaryGuide.SimpleUIPack;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

import Main.ApothecaryGuide.MainApp;
import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

public class uiPiPScreen extends uiBase 
{
    private ScreenBase viewScreen;
    private FrameBuffer fbo;
    private TextureRegion region;
    private Vector3 pipPos = new Vector3();
    private boolean transition = false, visible = true, bordered = true;

    public uiPiPScreen(Rectangle area, ScreenBase child, ArrayList<Object> AD) 
    {
        super(area, AD);
        this.viewScreen = child;

        fbo = new FrameBuffer(Pixmap.Format.RGBA8888,
                              (int)Math.max(1, area.width),
                              (int)Math.max(1, area.height),
                              false);

        region = new TextureRegion(fbo.getColorBufferTexture());
        region.flip(false, true); // Correct OpenGL FBO Y-flip
        
        focusable = true;
    }

    @Override
    public void draw() 
    {
        MainApp g = getMainApp();
        if (transition)
        {
            transition = false;
            if (getParentScreen() != null && getParentScreen().getInstance() != null)
            {
                getParentScreen().getInstance().reset();
            }
            g.changeScreen("StartPage");
            return;
        }

        if (visible && viewScreen != null)
        {
            // 1. Flush and end parent batch if active before redirecting to FBO
            if (g.batch.isDrawing()) 
            {
                g.batch.end();
            }

            fbo.begin();
            Gdx.gl.glViewport(0, 0, (int)VRect.width, (int)VRect.height);
            Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

            // Match child camera viewport exactly to global UI resolution so coordinates don't shift
            OrthographicCamera childCam = viewScreen.getCamera();
            childCam.viewportWidth = MainApp.rwidth;
            childCam.viewportHeight = MainApp.rheight;
            childCam.zoom = 1f;
            childCam.position.set(MainApp.rwidth / 2f, MainApp.rheight / 2f, 0); // Native center
            childCam.update();

            g.batch.setProjectionMatrix(childCam.combined);
            g.shape.setProjectionMatrix(childCam.combined);

            viewScreen.drawElements(true); // Draw child elements natively[cite: 8]

            if (g.batch.isDrawing()) g.batch.end();
            fbo.end();

            // 3. Restore main hardware viewport and parent camera matrix
            OrthographicCamera parentCam = getParentScreen().getInstance().getCamera();
            Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            
            g.batch.setProjectionMatrix(parentCam.combined);
            g.shape.setProjectionMatrix(parentCam.combined);

            // 4. Render FBO texture to master frame
            g.batch.begin();
                g.batch.draw(region, VRect.x, VRect.y, VRect.width, VRect.height);
            g.batch.end();

            // Render outline frame
            if (bordered)
            {
                g.shape.begin(ShapeType.Line);
                    g.shape.setColor(uiColor);
                    g.shape.rect(VRect.x, VRect.y, VRect.width, VRect.height);
                g.shape.end();
            }
        }
    }
    
    @Override
    public void updateZoom()
    {
        if (getParentScreen() == null || getParentScreen().getInstance() == null) return;

        OrthographicCamera parentCam = getParentScreen().getInstance().getCamera();
        
        // World-space camera frustum bounds
        float camMinX = parentCam.position.x - (parentCam.viewportWidth * parentCam.zoom) / 2f;
        float camMaxX = parentCam.position.x + (parentCam.viewportWidth * parentCam.zoom) / 2f;
        float camMinY = parentCam.position.y - (parentCam.viewportHeight * parentCam.zoom) / 2f;
        float camMaxY = parentCam.position.y + (parentCam.viewportHeight * parentCam.zoom) / 2f;

        // Check if PiP frame center falls within the active camera view frustum during zoom-in
        float pipCenterX = VRect.x + VRect.width / 2f;
        float pipCenterY = VRect.y + VRect.height / 2f;

        if (parentCam.zoom <= 0.3f)
        {
            if (pipCenterX >= camMinX && pipCenterX <= camMaxX &&
                pipCenterY >= camMinY && pipCenterY <= camMaxY)
            {
                transition = true;
            }
        }
    }
    
    public void setVisible(boolean b)
    {
        this.visible = b;
    }
    
    public boolean getVisibility()
    {
        return visible;
    }
    
    @Override
    public void configure(uiBaseDefinition def)
    {
        super.configure(def);
    }
}