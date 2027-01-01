package com.mygdx.SimpleUIPack;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;

import com.mygdx.game.MainApp;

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
		registerAction("exitApp", () -> Gdx.app.exit());
		registerAction("openMainMenu", () -> MA.changeScreen("MainMenu"));
		registerAction("openSettings", () -> MA.changeScreen("Settings"));
		registerAction("openEditor", () -> MA.changeScreen("Editor"));
		registerAction("openWorldGeneration", () -> MA.changeScreen("WorldGeneration"));
		registerAction("startGame", () -> MA.changeScreen(MA.getWorldsExist() ? "WorldLoad" : "WorldGeneration"));
		registerAction("createWorld", () -> MA.wgScreen.createWorld());
		registerAction("loadWorld", () -> MA.wlScreen.loadSelected());
		registerAction("resumeGame", () -> MA.gScreen.resumeGame());
		registerAction("saveAndMenu", () -> MA.gScreen.saveAndQuitToMenu());
		registerAction("saveAndExit", () -> MA.gScreen.saveAndExit());
		registerAction("goBack", () -> MA.goBackAScreen());
		registerAction("openDamageTest", () -> MA.changeScreen("DamageTest"));
		registerAction("resetDamageTest", () -> MA.dScreen.resetShip());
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
