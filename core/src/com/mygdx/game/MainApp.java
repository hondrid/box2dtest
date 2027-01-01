package com.mygdx.game;


import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import com.mygdx.SimpleUIPack.ActionRegistry;
import com.mygdx.SimpleUIPack.InputProcessorBase;
import com.mygdx.SimpleUIPack.ScreenBase;
import com.mygdx.SimpleUIPack.ScreenBuilder;
import com.mygdx.SimpleUIPack.Screens;
import com.mygdx.SimpleUIPack.ShapeRendererExt;


import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;

/*
 * Screens are laid out in assets/ui/*.json; their buttons trigger actions in ActionRegistry.
 *
 * expand and maybe add an extension similar to shaperenderext but for batch.
 * expand the input processors to contain isActive or something, to toggle which is active.
 * 
 * Maybe make a file handler class to deal with all the file stuff.
 * and maybe a screen handler to deal with the screen/input processor stuff.
 */
public class MainApp extends Game
{
	public static final int rwidth = 1920, rheight = 1080;
	public boolean debug = false, debugDraw = false, mouseDebug = false;

	public PolygonSpriteBatch batch, overlayBatch;
	public ShapeRendererExt shape;
	
	//Shattered Orbit?
	//▲△▶▷▼▽◀◁↺↻⍟⎔⎆⎉☢☣❄⸙
	public BitmapFont titleFont, font;
	public ScreenMainMenu startScreen;
	public ScreenGame gScreen;
	public ScreenWorldGeneration wgScreen;
	public ScreenWorldLoad wlScreen;
	public ScreenSettings sScreen;
	public ScreenEditor eScreen;
	public ScreenDamageTest dScreen;
	public ScreenField fScreen;
	public ScreenInterior iScreen;
	
	public ArrayList<ScreenBase> screens = new ArrayList<ScreenBase>();
	public ArrayList<String> worldNames = new ArrayList<String>();
	
	private ActionRegistry actions;
	private final ArrayList<ScreenBase> history = new ArrayList<ScreenBase>();
	private final ArrayList<InputProcessorBase> inputs = new ArrayList<InputProcessorBase>();
	
	public File SaveDir = new File(System.getProperty("user.home")+"\\Saved Games\\SpaceFort\\");
	public boolean init = (SaveDir.exists()) ? true : false;
	
	public File settings = new File(SaveDir+"\\settings.txt");
	public File WorldsDir = new File(SaveDir+"\\Worlds\\");
	public File newWorldDir, currentWorldDir, currentSectorDir, prevSectorDir;
	public FileHandle currentOverlay, prevOverlay, curShipDir, curShipData;
	
	public boolean worldsExist, doneInit = false;

	public Color uiColor = Color.TEAL;
	
	@Override
	public void create () 
	{
		if(init)
		{
			worldsExist = (WorldsDir.list().length!=0) ? true : false;
			if(worldsExist)
			{
				for(String s1 : WorldsDir.list())
				{
					worldNames.add(s1);
				}
			}
			else
			{
				
			}
		}
		else
		{
			SaveDir.mkdir();
			WorldsDir.mkdir();
			try 
			{
				settings.createNewFile();
			} catch (IOException e) 
			{
				e.printStackTrace();
			}
			worldsExist = (WorldsDir.list().length!=0) ? true : false;
		}
		
		
		//Batches
		batch = new PolygonSpriteBatch();
		overlayBatch = new PolygonSpriteBatch();
		shape = new ShapeRendererExt();
		
		//Fonts
		titleFont = new BitmapFont(Gdx.files.internal("BlueTitle2.fnt"), false);
		font = new BitmapFont(Gdx.files.internal("TimesNewRoman_Symbols.fnt"),false);
		
		actions = new ActionRegistry(this);
		
		//SCREENS!!!
		startScreen = addScreen("ui/main_menu.json", ScreenMainMenu.class);
		wgScreen = addScreen("ui/world_generation.json", ScreenWorldGeneration.class);
		wlScreen = addScreen("ui/world_load.json", ScreenWorldLoad.class);
		gScreen = addScreen("ui/game.json", ScreenGame.class);
		sScreen = addScreen("ui/settings.json", ScreenSettings.class);
		eScreen = addScreen("ui/editor.json", ScreenEditor.class);
		dScreen = addScreen("ui/damage_test.json", ScreenDamageTest.class);
		fScreen = addScreen("ui/field.json", ScreenField.class);
		iScreen = addScreen("ui/interior.json", ScreenInterior.class);
		
		changeScreen("MainMenu");
	}
	
	private <T extends ScreenBase> T addScreen(String layout, Class<T> type)
	{
		ArrayList<Object> appData = new ArrayList<Object>();
		appData.add(this);
		appData.add(null); // camera, filled in by the screen
		appData.add(null); // screen info, filled in by the builder
		T screen = ScreenBuilder.buildScreen(layout, appData, type);
		screens.add(screen);
		inputs.add(screen instanceof ScreenGame
				? new InputProcessorGame((ScreenGame) screen)
				: screen instanceof ScreenDamageTest
				? new InputProcessorDamageTest((ScreenDamageTest) screen)
				: screen instanceof ScreenEditor
				? new InputProcessorEditor((ScreenEditor) screen)
				: screen instanceof ScreenField
				? new InputProcessorField((ScreenField) screen)
				: screen instanceof ScreenInterior
				? new InputProcessorInterior((ScreenInterior) screen)
				: new InputProcessorBase(screen));
		return screen;
	}
	
	@Override
	public void render () 
	{
        //Clear the Screen
        Gdx.gl.glClearColor(1, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //Render the current Screen
        super.render();
	}
	public void changeScreen(String name)
	{
		ScreenBase next = null;
		for(ScreenBase s : screens)
		{
			if(s.info == Screens.fromName(name))
			{
				next = s;
			}
		}
		if(next == null)
		{
			throw new IllegalArgumentException("No such screen: " + name);
		}
		if(getScreen() != null)
		{
			history.add(getActiveScreen());
		}
		show(next);
	}
	
	public void goBackAScreen()
	{
		if(!history.isEmpty())
		{
			show(history.remove(history.size()-1));
		}
	}
	
	private void show(ScreenBase next)
	{
		ScreenBase past = getActiveScreen();
		if(past != null)
		{
			inputs.get(screens.indexOf(past)).setActive(false);
			past.reset();
		}
		if(next == startScreen)
		{
			history.clear();
			worldNames.clear();
			for(String s1 : WorldsDir.list())
			{
				worldNames.add(s1);
			}
		}
		setScreen(next);
		InputProcessorBase input = inputs.get(screens.indexOf(next));
		input.setActive(true);
		Gdx.input.setInputProcessor(input);
	}
	
	public ScreenBase getActiveScreen()
	{
		return (ScreenBase) getScreen();
	}
	
	/** Runs after the current input event, so a screen never changes in the middle of a click. */
	public void triggerAction(final String id)
	{
		Gdx.app.postRunnable(() -> actions.triggerAction(id));
	}
	
	public BitmapFont getTitleFont() 
	{
		// TODO Auto-generated method stub
		return titleFont;
	}
	
	public BitmapFont getFont()
	{
		return font;
	}
	
	public int getScreenKey(ArrayList<Screen> p2, Screen s)
	{
		int size = p2.size();
		int i = 0;
		if(size>=1)
		{
			while(i<size)
			{
				if(p2.get(i)==s)
				{
					break;
				}
				else
				{
					i++;
				}
			}
		}
		return i;
	}
	
	public boolean getWorldsExist()
	{
		return worldsExist;
	}
	
	public ArrayList<String> getWorldNames()
	{
		return worldNames;
	}
	
	public boolean createWorldFolder(String s)
	{
		String pruned = s.replace(' ', '_');
		newWorldDir = new File(WorldsDir+"\\"+pruned);
		if(worldsExist)
		{
			if(newWorldDir.exists())
			{
				return false;
			}
			else
			{
				worldNames.add(newWorldDir.getName());
				initCurrentWorld(pruned);
				return true;
			}
		}
		else
		{
			worldNames.add(newWorldDir.getName());
			initCurrentWorld(pruned);
			return true;
		}
	}
	public void initCurrentWorld(String s)
	{
		currentWorldDir = new File(WorldsDir+"\\"+s);
		if(!currentWorldDir.exists())
		{
			currentWorldDir.mkdir();
		}
		curShipDir = new FileHandle(currentWorldDir+"\\ships\\");
		if(!curShipDir.exists())
		{
			curShipDir.mkdirs();
			curShipData = new FileHandle(curShipDir+"\\ship.dat");
			PrintWriter p = new PrintWriter(curShipData.write(false));
			p.print(500+","+500+","+960+","+540+",shipSmall.png");
			p.close();
		}
		worldsExist = true;
	}
	public void setCurrentWorld(int i) 
	{
		currentWorldDir = new File(WorldsDir+"\\"+worldNames.get(i)+"\\");
		curShipDir = new FileHandle(currentWorldDir+"\\ships\\");
		if(!curShipDir.exists())
		{
			curShipDir.mkdirs();
			curShipData = new FileHandle(curShipDir+"\\ship.dat");
		}
		else
		{
			curShipData = new FileHandle(curShipDir+"\\ship.dat");
		}
	}
	public void setSectorFolder(int sx ,int sy)
	{
		int loc = sx*1000+sy;
		currentSectorDir = new File(currentWorldDir+"\\"+loc);
		if(!currentSectorDir.exists())
		{
			currentSectorDir.mkdir();
		}
		prevSectorDir = new File(currentSectorDir.getAbsolutePath());
		prevOverlay = new FileHandle(currentOverlay.file());
		currentOverlay = new FileHandle(currentSectorDir+"\\overlay.png");
		PrintWriter p = new PrintWriter(curShipData.write(false));
		p.print(sx+","+sy);
		p.close();
	}
	public void setSectorFolder(int[] cs)
	{
		
		prevSectorDir = new File(currentSectorDir.getAbsolutePath());
		prevOverlay = new FileHandle(currentOverlay.file());
		int loc = cs[0]*1000+cs[1];
		currentSectorDir = new File(currentWorldDir+"\\"+loc);
		if(!currentSectorDir.exists())
		{
			currentSectorDir.mkdir();
		}
		currentOverlay = new FileHandle(currentSectorDir+"\\overlay.png");
	}
	
	public void initSectorFolder(int[] cs)
	{
		int loc = cs[0]*1000+cs[1];
		currentSectorDir = new File(currentWorldDir+"\\"+loc);
		prevSectorDir = new File(currentSectorDir.getAbsolutePath());
		if(!currentSectorDir.exists())
		{
			currentSectorDir.mkdir();
		}
		currentOverlay = new FileHandle(currentSectorDir+"\\overlay.png");
	}
	
	public void saveShipData(EntityPlayerShip ship)
	{
		if(curShipData.exists())
		{
			int x = (int) ship.getPos().x;
			int y = (int) ship.getPos().y;
			PrintWriter p = new PrintWriter(curShipData.write(false));
			p.print(ship.getSector()[0]+","+ship.getSector()[1]+","+x+","+y+","+ship.getTextureFile());
			p.close();
		}
		
	}
	
	public String[] loadShip()
	{
		String[] s;
		if(curShipData.exists())
		{
			s = curShipData.readString().split(",");
		}
		else
		{
			s = new String[5];
			s[0] = "500";
			s[1] = "500";
			s[2] = "960";
			s[3] = "540";
			s[4] = "shipSmall.png";
		}
		return s;
	}
	
	public boolean initOverlay(int[] cs)
	{
		int loc = cs[0]*1000+cs[1];
		currentOverlay = new FileHandle(currentWorldDir+"\\"+loc+"\\overlay.png");
		if(currentOverlay.exists())
		{
			return true;
		}
		else
		{
			return false;
		}
	}
	
	public boolean checkOverlay()
	{
		if(currentOverlay.exists())
		{
			return true;
		}
		else
		{
			return false;
		}
		
	}
	
	public void saveCurOverlay(Pixmap pm)
	{
		PixmapIO.writeCIM(currentOverlay, pm);
	}
	
	public void saveOverlay(Pixmap pm)
	{
		PixmapIO.writeCIM(prevOverlay, pm);
	}
	
	public Pixmap loadOverlay()
	{
		return PixmapIO.readCIM(currentOverlay);
	}

	public File getSectorDir()
	{
		return currentSectorDir;
	}
	
	public Color getUiColor()
	{
		return uiColor;
	}
	
	public void setUiColor(Color c)
	{
		uiColor = c;
		for(ScreenBase s : screens)
		{
			s.setUiColor(c);
		}
	}
	
	@Override
	public void dispose () 
	{
		batch.dispose();
		titleFont.dispose();
		font.dispose();
		overlayBatch.dispose();
		shape.dispose();
	}


}
