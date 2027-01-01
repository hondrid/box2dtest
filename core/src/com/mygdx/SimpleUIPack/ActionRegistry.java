package Main.ApothecaryGuide.SimpleUIPack;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;

import Main.ApothecaryGuide.MainApp;

public class ActionRegistry
{
	MainApp MA;
	Map<String, Object> actions = new HashMap<>();
	
	public ActionRegistry(final MainApp ma)
	{
		MA = ma;
		registerActions();
	}

	private void registerActions()
	{
		registerAction("exitApp",Gdx.app::exit);
		registerAction("openLifeTree", args -> 
		{
			MA.changeScreen("LifeTree");
		});
		registerAction("openSettings", args ->
		{
			MA.changeScreen("SettingsPage");
		});
		
		registerAction("openBook",args -> 
			{
				ScreenBase current = (ScreenBase) MA.getScreen();
				if(current.info==Screens.fromName("StartScreen"))
				{
					uiAnimatedBackground bg = (uiAnimatedBackground) current.elements.get(0);
					bg.play();
					com.badlogic.gdx.utils.Timer.schedule(new com.badlogic.gdx.utils.Timer.Task() 
					{
				        @Override
				        public void run() 
				        {
				            if (bg.finished) 
				            {
				                MA.changeScreen("IntroPage");
				                cancel(); // stop the timer
				            }
				        }
				    }, 0, 0.05f);
				}
				else
				{
					MA.changeScreen("IntroPage");
				}
			});
		
		registerAction("gotoPage", args -> {
		    int pageNum = ((Number) args.get("page")).intValue();
		    gotoPage(pageNum);
		});
		
		registerAction("goBack", args -> {
			MA.goBackAScreen();
		});
		
	}

	private void gotoPage(int pn)
	{
		
	}

	public void registerAction(String name, Runnable r)
	{
	    actions.put(name, r);
	}
	
	public void registerAction(String name, ActionWithArgs r)
	{
	    actions.put(name, r);
	}
	
	public void triggerAction(String name) 
	{
		triggerAction(name, Collections.emptyMap()); 
	}
    public void triggerAction(String name, Map<String,Object> args) 
    {
	    Object r = actions.get(name);
	    if(r instanceof Runnable) 
	    {
	    	((Runnable)r).run();
	    }
        else if (r instanceof ActionWithArgs) 
        {
        	((ActionWithArgs)r).run(args);
        }
        else 
        {
        	System.out.println("Unknown action: " + name);
        }
    }
}
