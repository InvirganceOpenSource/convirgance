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
import com.invirgance.convirgance.json.JSONArray;
import com.invirgance.convirgance.json.JSONObject;
import com.invirgance.convirgance.target.ByteArrayTarget;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jbanes
 */
public class JSONObjectOutputTest
{
    @Test
    public void testOutput() throws Exception
    {
        var expected = "{\"x\":123,\"y\":\"Hello World!\"}";
        var object = new JSONObject(expected);
        var array = new JSONArray<JSONObject>(object);
        
        var output = new JSONObjectOutput();
        var target = new ByteArrayTarget();
        
        output.write(target, array);
        
        assertEquals(expected, new String(target.getBytes(), "UTF-8"));
    }
    
    @Test
    public void testMultipleOutputs() throws Exception
    {
        var expected = "com.invirgance.convirgance.ConvirganceException: Stream contains more than one object. JSONObjectOutput only supports a single JSONObject output.";
        var record1 = "{\"x\":123,\"y\":\"Hello World!\"}";
        var record2 = "{\"x\":124,\"y\":\"Goodbye World!\"}";
        var array = new JSONArray<JSONObject>(new JSONObject(record1), new JSONObject(record2));
        
        var output = new JSONObjectOutput();
        var target = new ByteArrayTarget();
        
        var exception = assertThrows(ConvirganceException.class, () -> output.write(target, array));

        assertEquals(expected, exception.getMessage());
        assertEquals(0, target.getBytes().length);
    }
}
