package Main.ApothecaryGuide.SimpleUIPack;

import java.lang.reflect.Constructor;
import java.util.*;

/**
 * Unified registry of all known screens (core + user-defined).
 * Each screen must extend ScreenBase and have a constructor (ArrayList<Object>).
 */
public final class Screens 
{
    // Static registry
    private static final Map<String, Screens> byName = new LinkedHashMap<>();
    private static final Map<Integer, Screens> byId   = new LinkedHashMap<>();

    // Instance data
    public final int numType;
    public final String type;
    public final Class<? extends ScreenBase> screenClass;
    private final Constructor<? extends ScreenBase> ctor; // cached validated constructor
    
    
    private Screens(int id, String type, Class<? extends ScreenBase> cls) 
    {
        this.numType = id;
        this.type = type;
        this.screenClass = cls;

        // Validate constructor pattern (ArrayList<Object>)
        try 
        {
            this.ctor = cls.getConstructor(ArrayList.class);
        } catch (NoSuchMethodException e) 
        {
            throw new IllegalStateException(
                "Screen class " + cls.getName() +
                " must have a constructor(ArrayList<Object>)", e);
        }

        // Prevent duplicates
        if (getByname().containsKey(type.toLowerCase()) || byId.containsKey(id)) 
        {
            throw new IllegalStateException("Duplicate screen registration: " + type);
        }

        // Register
        getByname().put(type.toLowerCase(), this);
        byId.put(id, this);
    }

    // === Factory-like creation ===
    public ScreenBase create(ArrayList<Object> appData) 
    {
        try 
        {
            return ctor.newInstance(appData);
        } catch (Exception e) 
        {
            throw new RuntimeException("Failed to instantiate screen: " + type, e);
        }
    }

    // === Lookup ===
    public static Screens fromName(String name) 
    {
        return getByname().get(name.toLowerCase());
    }

    public static Screens fromId(int id) 
    {
        return byId.get(id);
    }

    public static int findByName(String name)
    {
    	return getByname().get(name.toLowerCase()).numType;
    }
    
    public static Collection<Screens> values() 
    {
        return Collections.unmodifiableCollection(getByname().values());
    }

    // === Registration ===
    public static Screens register(int id, String type, Class<? extends ScreenBase> cls) 
    {
        return new Screens(id, type, cls);
    }
    
    public static Screens register(String type, Class<? extends ScreenBase> cls) 
    {
    	return new Screens(byId.size(), type, cls);
    }

	public static Map<String, Screens> getByname() 
	{
		return byName;
	}
	
	
	private ScreenBase instance;

	public ScreenBase getInstance() 
	{
	    return instance;
	}

	public void setInstance(ScreenBase inst) 
	{
	    this.instance = inst;
	}
  
	public static void setInstance(String name, ScreenBase inst) {
	    Screens scr = fromName(name);
	    if (scr == null)
	        throw new IllegalArgumentException("No such screen: " + name);
	    scr.setInstance(inst);
	}

	public static void setInstance(int id, ScreenBase inst) 
	{
	    Screens scr = fromId(id);
	    if (scr == null)
	        throw new IllegalArgumentException("No such screen id: " + id);
	    scr.setInstance(inst);
	}

	// Get registered instance
	public static ScreenBase getInstance(String name) 
	{
	    Screens scr = fromName(name);
	    return scr != null ? scr.getInstance() : null;
	}

	public static ScreenBase getInstance(int id) 
	{
	    Screens scr = fromId(id);
	    return scr != null ? scr.getInstance() : null;
	}

	// Create an instance AND register it
	public ScreenBase createAndRegister(ArrayList<Object> data) {
	    ScreenBase inst = create(data);
	    this.instance = inst;
	    return inst;
	}
}
