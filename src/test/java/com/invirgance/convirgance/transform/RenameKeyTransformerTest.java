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
package com.invirgance.convirgance.transform;

import com.invirgance.convirgance.ConvirganceException;
import com.invirgance.convirgance.json.JSONObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author jbanes
 */
public class RenameKeyTransformerTest
{
    @Test
    public void testConstructors()
    {
        var transformer1 = new RenameKeyTransformer("x", "y");
        var transformer2 = new RenameKeyTransformer(new String[]{"x", "a"}, new String[]{"y", "b"});
        var source1 = new JSONObject("{\"x\":123}");
        var source2 = new JSONObject("{\"x\":123,\"a\":456}");
        
        assertEquals("{\"y\":123}", transformer1.transform(source1).toString());
        assertEquals("{\"y\":123,\"b\":456}", transformer2.transform(source2).toString());
    }
    
    @Test
    public void testSetters()
    {
        var transformer = new RenameKeyTransformer();
        var source = new JSONObject("{\"x\":123,\"a\":456}");
        
        transformer.setFrom(new String[]{"x", "a"});
        transformer.setTo(new String[]{"y", "b"});
        
        assertEquals("{\"y\":123,\"b\":456}", transformer.transform(source).toString());
    }
    
    @Test
    public void testExceptions()
    {
        var transformer = new RenameKeyTransformer();
        var source = new JSONObject("{\"x\":123,\"a\":456}");
        
        var exception = assertThrows(ConvirganceException.class, () -> transformer.transform(source));
        
        assertEquals("From is not set", exception.getMessage());
        
        transformer.setFrom(new String[]{"x", "a"});
        
        exception = assertThrows(ConvirganceException.class, () -> transformer.transform(source));
        
        assertEquals("To is not set", exception.getMessage());
        
        transformer.setTo(new String[]{"y"});
        
        exception = assertThrows(ConvirganceException.class, () -> transformer.transform(source));
        
        assertEquals("From[2] and To[1] array sizes don't match", exception.getMessage());
    }
}
