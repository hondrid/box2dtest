package com.mygdx.SimpleUIPack;

import java.util.ArrayList;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import com.mygdx.game.MainApp;
/*
 * work on pip, screens should beable to display screens, and if zoomable transition to said PiP screen.
 * 
 */
public class ScreenBase implements Screen
{
	private MainApp g;
	private OrthographicCamera camera;
	private uiBase uiRoot;
	public ArrayList<Object> AppData = new ArrayList<Object>();
	public ArrayList<uiBase> elements = new ArrayList<uiBase>(), addedElements = new ArrayList<uiBase>(), tempElements = new ArrayList<uiBase>();
	public float zoomAmount = 1f;
	public boolean first = true, movable = false, canZoom = false, paused = false;
	public Screens info = null;

	public int rwidth2 = Gdx.graphics.getWidth()/2;

	public int rheight2 = Gdx.graphics.getHeight()/2;

	public ScreenBase(ArrayList<Object> AD)
	{
		AppData = AD;
		g = (MainApp) AppData.get(0);
		info = (Screens) AppData.get(2);
		this.camera = new OrthographicCamera(MainApp.rwidth, MainApp.rheight);
		camera.position.set(MainApp.rwidth / 2f, MainApp.rheight / 2f, 0);
		camera.update();
		AppData.set(1,this.camera);
	}
	
	public ScreenBase(MainApp MA,  OrthographicCamera cam, Screens info)
	{
		g = MA;
		setCamera(cam);
		this.info = info;
		AppData.add(g);
		AppData.add(getCamera()); 
		AppData.add(info);
		
		uiRoot = new uiBase(new Rectangle(0, 0, MainApp.rwidth, MainApp.rheight), AppData);
		elements.addAll(uiRoot.subs);
		if(uiRoot.type==ui.TabbedPanel)
		{
			uiTabbedPanel p = (uiTabbedPanel) uiRoot;
			for(Map.Entry<String, ArrayList<uiBase>> map : p.getSubsubs().entrySet())
			{
				elements.addAll(map.getValue());
			}
		}
		camera.zoom = zoomAmount;
	}
    
	@Override
	public void show()
	{
		
	}

	@Override
	public void render(float delta)
	{
		//System.out.println(this+" has "+elements);
		if(first)
		{
			first = false;
		}
		if(paused)
		{
			return;
		}
		if(!paused)
		{
			camera.update();
			g.batch.setProjectionMatrix(camera.combined);
			drawElements();
		}
	}

	@Override
	public void resize(int width, int height)
	{
		
		
	}

	@Override
	public void pause()
	{
		
		paused = true;
	}

	@Override
	public void resume()
	{
		paused = false;
	}

	@Override
	public void hide()
	{
		
	}

	@Override
	public void dispose()
	{
		
	}
	
	public void drawElements()
	{
		drawElements(false);
	}
	
	public void drawElements(boolean Override)
	{
		if(addedElements.size()!=0)
		{
			for(uiBase b : addedElements)
			{
				if(elements.contains(b))
				{
					return;
				}
				else
				{
					elements.add(b);
					tempElements.add(b);
				}
			}
			addedElements.clear();
		}
		if(tempElements.size()!=0&&first == true)
		{
			elements.removeAll(tempElements);
		}
		for(uiBase b : elements)
		{
			if(g.getActiveScreen().info==b.getParentScreen()||Override)
			{
				if(b.getMainApp()!=null)
				{
					b.type.uiClass.cast(b).draw();
				}
				else
				{
					System.out.println(b+" failed to draw due to missing app");
				}
				if(g.debug&&g.debugDraw)
				{
					System.out.println("draw: "+b+", "+g.getActiveScreen());
				}
			}
			else
			{
				if(g.debug&&g.debugDraw)
				{
					System.out.print("Skipped "+b);
					if(b.getParentScreen()==null)
					{
						System.out.println(b+" has no screen assigned.");
					}
				}
			}
		}
	}
	
	public void updateElementsZoom()
	{
		for(uiBase b : elements)
		{
			if(g.getActiveScreen().info==b.getParentScreen())
			{
				if(b.getMainApp()!=null)
				{
					b.type.uiClass.cast(b).updateZoom();
				}
			}
		}
	}
		
	public ArrayList<uiBase> getElements()
	{
		return elements;
	}
	
	public void push(uiBase ele)
	{

		elements.add(ele);
		
		if(ele.Parent==null)
		{
			ele.Parent = ele;
		}
		if(g.debug)
		{
			System.out.println(ele + " added to elements array");
		}
		/*
		if(!(ele.type==ui.DropDown))
		{
			if(ele.getSubs().size()>0)
			{
				for(uiBase s : ele.getSubs())
				{
					elements.add(s);
					if(g.debug)
					{
						System.out.println(s + " added to elements array");
					}
					if(s.Parent==null)
					{
						s.Parent = ele;
					}
				}
			}
			if(ele.type==ui.TabbedPanel)
			{
				for(Map.Entry<String,ArrayList<uiBase>> l : ((uiTabbedPanel)ele).getSubsubs().entrySet())
				{
					for(uiBase sele : l.getValue())
					{
						elements.add(sele);
						if(g.debug)
						{
							System.out.println(sele + " added to elements array from "+ele);
						}
						sele.setParentScreen(info);
						sele.Parent = ele;
					}
				}
			}
		}
		else
		{
			elements.add(ele);
			elements.addAll(ele.subs);
			if(g.debug)
			{
				System.out.println(ele + " added to elements array");
			}
			if(ele.Parent==null)
			{
				ele.Parent = ele;
			}
			for(uiBase s : ele.getSubs())
			{
				elements.add(s);
			}
		}*/
		
	}
	
	public void setUiColor(Color c)
	{
		for(uiBase b : elements)
		{
			b.setUiColor(c);
		}
	}
	
	public void reset()
	{
		first = true;
		getCamera().zoom = 1f;
		for(uiBase b : elements)
		{
			if(b.type==ui.AnimatedBackground)
			{
				((uiAnimatedBackground)b).setCurrentFrame(0);
			}
			b.setClicked(false);
			resetFields(b);
		}
	}

	private void resetFields(uiBase b)
	{
		b.setHovering(false);
		if(b.type==ui.TextField)
		{
			b.setClicked(false);
			((uiTextField)b).reset();
		}
		for(uiBase sub : b.subs)
		{
			resetFields(sub);
		}
	}
	
	public void setFirst(boolean b)
	{
		first = b;
	}
	
	public boolean getFirst()
	{
		return first;
	}

	public MainApp getMainApp()
	{
		return g;
	}

	public void setMainApp(MainApp mainApp)
	{
		g = mainApp;
	}
	
	public int getRWidth()
	{
		return MainApp.rwidth;
	}
	
	public int getRHeight()
	{
		return MainApp.rheight;
	}
	
	public void setInfo(Screens i)
	{
		info = i;
		AppData.set(2,i);
	}
	
	public void setType(byte i)
	{
		for(Screens v : Screens.values())
		{
			if(v.numType==i)
			{
				info = v;
			}
		}
	}
	
	public void setRootUI(uiBase rui)
	{
		uiRoot = rui;
		push(uiRoot);
	}

	public void setBackground(uiAnimatedBackground bg)
	{
		
	}
	
	public OrthographicCamera getCamera()
	{
		return camera;
	}
	
	public void setCamera(OrthographicCamera camera)
	{
		this.camera = camera;
		if(elements.size()!=0)
		{
			for(uiBase b : elements)
			{
				b.setCamera(camera);
			}
		}
	}
	
	public void updateElementsCam(OrthographicCamera c)
	{
		for(uiBase b : elements)
		{
			b.setCamera(c);
		}
	}
	
	public void resetCamera() 
	{
	    OrthographicCamera cam = getCamera();
	    cam.position.set(MainApp.rwidth / 2f, MainApp.rheight / 2f, 0);
	    zoomAmount = 1f;
	    cam.zoom = 1f;
	    cam.update();
	    updateElementsCam(cam);
        g.batch.setProjectionMatrix(cam.combined);
        g.shape.setProjectionMatrix(cam.combined);
	    
	}
	
	public void translateCamera(float f, float h)
	{
		if(movable)
		{
			camera.translate(f*zoomAmount, h*zoomAmount);
			g.batch.setProjectionMatrix(camera.combined);
			drawElements();
		}
	}
	
	public float zoomCamera(float n)
	{
		//System.out.println(info.type+" "+canZoom);
		if(canZoom)
		{
			if(zoomAmount>=0.1&&zoomAmount<=2)
			{
				zoomAmount += n/10;
			}
			if(zoomAmount>2)
			{
				zoomAmount = 2f;
			}
			if(zoomAmount<0.1) 
			{
				zoomAmount = 0.1f;
			}
			camera.zoom = zoomAmount;
			//System.out.println(zoomAmount);
			camera.update();
			updateElementsZoom();
			g.batch.setProjectionMatrix(camera.combined);
			drawElements();
		}
		return zoomAmount;
	}
	

	/** Called once the screen's layout has been loaded. */
	protected void onBuilt()
	{
	}

	/** Returns the element with this "id" in the layout file. */
	public <T extends uiBase> T find(String id)
	{
		T found = find(elements, id);
		if(found==null)
		{
			throw new IllegalStateException("No element with id '"+id+"' on screen "+info.type);
		}
		return found;
	}

	@SuppressWarnings("unchecked")
	private <T extends uiBase> T find(Iterable<uiBase> list, String id)
	{
		for(uiBase b : list)
		{
			if(id.equals(b.id))
			{
				return (T) b;
			}
			T found = find(b.subs, id);
			if(found==null && b instanceof uiTabbedPanel)
			{
				for(ArrayList<uiBase> tab : ((uiTabbedPanel)b).getSubsubs().values())
				{
					if(found==null)
					{
						found = find(tab, id);
					}
				}
			}
			if(found!=null)
			{
				return found;
			}
		}
		return null;
	}
}
