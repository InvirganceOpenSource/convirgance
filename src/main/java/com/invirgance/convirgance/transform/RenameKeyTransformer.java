package com.invirgance.convirgance.transform;

import com.invirgance.convirgance.ConvirganceException;
import com.invirgance.convirgance.json.JSONObject;
import com.invirgance.convirgance.wiring.annotation.Wiring;

/**
 * Renames the key (or keys) from the specified <code>from</code> name to the
 * specified <code>to</code> name.
 * 
 * @author jbanes
 */
@Wiring
public class RenameKeyTransformer implements IdentityTransformer
{
    private String[] from;
    private String[] to;

    /**
     * Creates object without <code>from</code> or <code>to</code> set. You must
     * call {@link #setFrom(String[])} and {@link #setTo(String[])} before this
     * transformer can be used.
     */
    public RenameKeyTransformer()
    {
    }

    /**
     * Initializes with a <code>from</code> and <code>to</code> mapping.
     * 
     * @param from the key to replace in the existing record
     * @param to the updated key to associate the value with
     */
    public RenameKeyTransformer(String from, String to)
    {
        this(new String[]{from}, new String[]{to});
    }
    
    /**
     * Initializes with multiple <code>from</code> and <code>to</code> mappings.
     * The size of the arrays must match or a {@link ConvirganceException} will
     * be thrown when attempting a transformation.
     * 
     * @param from array of keys to replace in the existing record 
     * @param to array of updated keys to associate the previous values with
     */
    public RenameKeyTransformer(String[] from, String[] to)
    {
        this.from = from;
        this.to = to;
    }

    /**
     * An array of keys to find in the record
     * 
     * @return array of keys to find in the record
     */
    public String[] getFrom()
    {
        return from;
    }

    /**
     * Set the array of keys to find in the record
     * 
     * @param from array of keys to find in the record
     */
    public void setFrom(String[] from)
    {
        this.from = from;
    }

    /**
     * The key names to rename the <code>from</code> key to.
     * 
     * @return key names to rename each key to
     */
    public String[] getTo()
    {
        return to;
    }

    /**
     * Set the key names to rename the <code>from</code> key to. This array size
     * must match the array size of <code>from</code>.
     * 
     * @param to key names to rename each key to
     */
    public void setTo(String[] to)
    {
        this.to = to;
    }
    
    @Override
    public JSONObject transform(JSONObject record) throws ConvirganceException
    {
        if(from == null) throw new ConvirganceException("From is not set");
        if(to == null) throw new ConvirganceException("To is not set");
        if(from.length != to.length) throw new ConvirganceException("From[" + from.length + "] and To[" + to.length + "] array sizes don't match");
        
        for(var i=0; i<from.length; i++)
        {
            if(record.containsKey(from[i])) record.put(to[i], record.remove(from[i]));
        }
        
        return record;
    }
}
