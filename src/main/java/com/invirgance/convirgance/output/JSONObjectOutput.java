/*
 * The MIT License
 *
 * Copyright 2026 jbanes.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package com.invirgance.convirgance.output;

import com.invirgance.convirgance.ConvirganceException;
import com.invirgance.convirgance.json.JSONObject;
import com.invirgance.convirgance.target.Target;
import com.invirgance.convirgance.wiring.annotation.Wiring;

/**
 * Writes out a single JSONObject rather than writing out an array like 
 * {@link JSONOutput}. Note that this output will fail with a {@link ConvirganceException}
 * if the set being written contains more than one record. 
 * 
 * @author jbanes
 */
@Wiring
public class JSONObjectOutput implements Output
{
    /**
     * Returns the MIME type 'application/json'
     * 
     * @return the mime type for this format
     */
    @Override
    public String getContentType()
    {
        return "application/json";
    }
    
    @Override
    public OutputCursor write(Target target)
    {
        return new OutputCursor() {
            
            private JSONObject record;
            private boolean error;
            private boolean closed;
            
            @Override
            public void write(JSONObject record)
            {
                if(this.record != null) 
                {
                    this.error = true; // Make sure there's no output
                    
                    throw new ConvirganceException("Stream contains more than one object. " + JSONObjectOutput.class.getSimpleName() + " only supports a single JSONObject output.");
                }
                
                this.record = record;
            }

            @Override
            public void close() throws Exception
            {
                if(closed) return;
                if(record == null) record = new JSONObject();
                if(!error) target.writeString(record.toString(), "UTF-8");
                
                closed = true;
            }
        };
    }
    
}
