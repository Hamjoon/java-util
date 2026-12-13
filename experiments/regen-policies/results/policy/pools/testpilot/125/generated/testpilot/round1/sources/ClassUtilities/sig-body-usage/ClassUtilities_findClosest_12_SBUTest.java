package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ClassUtilities_findClosest_12_SBUTest {

    @Test
    public void testFindClosest() {
        // Prepare a map of candidate classes to arbitrary handler strings
        Map<Class<?>, String> handlers = new HashMap<>();
        handlers.put(Number.class, "NumberHandler");
        handlers.put(Integer.class, "IntegerHandler");
        handlers.put(Object.class, "ObjectHandler");

        // 1. Direct match – should return the exact handler without further searching
        String resultDirect = ClassUtilities.findClosest(Integer.class, handlers, "DefaultHandler");
        assertEquals("IntegerHandler", resultDirect);

        // 2. Closest superclass – Double extends Number, so NumberHandler is nearer than ObjectHandler
        String resultNumber = ClassUtilities.findClosest(Double.class, handlers, "DefaultHandler");
        assertEquals("NumberHandler", resultNumber);

        // 3. Closest superclass when the exact class is not present – String extends Object only
        String resultObject = ClassUtilities.findClosest(String.class, handlers, "DefaultHandler");
        assertEquals("ObjectHandler", resultObject);

        // 4. No candidates match – should fall back to the supplied default
        Map<Class<?>, String> emptyMap = new HashMap<>();
        String resultDefault = ClassUtilities.findClosest(Thread.class, emptyMap, "DefaultHandler");
        assertEquals("DefaultHandler", resultDefault);
    }
}
