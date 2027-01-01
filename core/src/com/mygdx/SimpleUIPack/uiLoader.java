package Main.ApothecaryGuide.SimpleUIPack;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

import Main.ApothecaryGuide.SimpleUIPack.JSONDefinitions.uiBaseDefinition;

public class uiLoader
{
    public static uiBaseDefinition loadLayout(String filePath) 
    {
        Json json = new Json();
        FileHandle file = Gdx.files.internal(filePath);
        return json.fromJson(uiBaseDefinition.class, file);
    }
}
