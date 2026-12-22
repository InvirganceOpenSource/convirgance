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
package com.invirgance.convirgance.transform.sets;

import com.invirgance.convirgance.CloseableIterator;
import com.invirgance.convirgance.input.InputCursor;
import com.invirgance.convirgance.json.JSONObject;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Combines multiple streams of data into a single stream. Can be used to merge
 * disparate sources such as files and database queries into a single resulting
 * stream.
 * <br><br>
 * Does not attempt to de-duplicate data.
 *
 * @author jbanes
 */
public class UnionIterable implements InputCursor<JSONObject>
{
    private List<Iterable<JSONObject>> streams;

    /**
     * Creates a UnionIterable to merge the provided streams
     * @param streams the streams to merge into one
     */
    public UnionIterable(Iterable<JSONObject>... streams)
    {
        this.streams = Arrays.asList(streams);
    }

    /**
     * Returns an iterator that streams through each source sequentially
     * 
     * @return An iterator that contains the supplied streams
     */
    @Override
    public CloseableIterator<JSONObject> iterator()
    {
        final Iterable<JSONObject>[] streams = this.streams.toArray(Iterable[]::new);
        
        return new CloseableIterator<JSONObject>() {
            
            private Iterator<JSONObject> iterator;
            private int index = 0;
            
            @Override
            public boolean hasNext()
            {
                while(index < streams.length && (iterator == null || !iterator.hasNext())) 
                {
                    iterator = streams[index++].iterator();
                }
                
                return (iterator != null && iterator.hasNext());
            }

            @Override
            public JSONObject next()
            {
                while(index < streams.length && (iterator == null || !iterator.hasNext())) 
                {
                    iterator = streams[index++].iterator();
                }
                
                return iterator.next();
            }

            @Override
            public void close() throws Exception
            {
                if(iterator instanceof CloseableIterator)
                {
                    ((CloseableIterator)iterator).close();
                }
            }
        };
    }
    
}
