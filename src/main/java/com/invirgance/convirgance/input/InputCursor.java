/*
 * Copyright 2024 INVIRGANCE LLC

Permission is hereby granted, free of charge, to any person obtaining a copy 
of this software and associated documentation files (the “Software”), to deal 
in the Software without restriction, including without limitation the rights to 
use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies 
of the Software, and to permit persons to whom the Software is furnished to do 
so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all 
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED “AS IS”, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR 
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, 
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE 
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER 
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, 
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE 
SOFTWARE.
 */
package com.invirgance.convirgance.input;

import com.invirgance.convirgance.CloseableIterator;
import com.invirgance.convirgance.ConvirganceException;
import com.invirgance.convirgance.json.JSONObject;
import java.util.Collection;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Extends Iterable to provide a CloseableIterator that can be terminated before
 * all data is read without leaking resources.
 *
 * @author jbanes
 * @param <T> the type of data for the input cursor. This will be {@link JSONObject} in most cases.
 */
public interface InputCursor<T> extends Iterable<T>
{
    @Override
    public CloseableIterator<T> iterator();
    
    /**
     * Opens the iterator, retrieves the first record, and automatically closes the stream.
     * 
     * @return the first record or null if no records
     */
    public default T first()
    {
        try(CloseableIterator<T> iterator = this.iterator())
        {
            if(!iterator.hasNext()) return null;
            
            return iterator.next();
        }
        catch(Exception e)
        {
            throw new ConvirganceException(e);
        }
    }
    
    /**
     * Opens the iterator, iterates through the records, and returns the last value.
     * 
     * @return the last record or null if no records
     */
    public default T last()
    {
        T value = null;
        
        try(CloseableIterator<T> iterator = this.iterator())
        {
            while(!iterator.hasNext()) value = iterator.next();
        }
        catch(Exception e)
        {
            throw new ConvirganceException(e);
        }
        
        return value;
    }
    
    /**
     * Returns true if the underlying stream contains records. Note that this 
     * runs the underlying query or I/O operation, so only call this method if
     * you have no intention of otherwise reading the data.
     * 
     * @return true if the underlying stream contains records
     */
    public default boolean hasRecords()
    {
        return (first() != null);
    }
    
    /**
     * Convert this <code>Iterable&lt;T&gt;</code> into a <code>Stream&lt;T&gt;</code>
     * to perform Java Streams operations on this data.
     * 
     * @return the data stream converted to a <code>Stream&lt;T&gt;</code>
     */
    public default Stream<T> stream()
    {
        if(this instanceof Collection) return ((Collection<T>)this).stream();
        
        return StreamSupport.stream(this.spliterator(), false);
    }
}
