package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SBUTest {

    @Test
    public void testFindClosest() {
        // Prepare a map of candidate classes to simple string handlers.
        Map<Class<?>, String> handlers = new HashMap<>();
        handlers.put(Number.class, "NumberHandler");
        handlers.put(Integer.class, "IntegerHandler");
        handlers.put(Object.class, "ObjectHandler");

        String defaultHandler = "DefaultHandler";

        // 1. Exact match should win over inheritance or default.
        String exact = ClassUtilities.findClosest(Integer.class, handlers, defaultHandler);
        assertEquals("IntegerHandler", exact);

        // 2. Inheritance match: Double extends Number, so NumberHandler should be returned.
        String inheritance = ClassUtilities.findClosest(Double.class, handlers, defaultHandler);
        assertEquals("NumberHandler", inheritance);

        // 3. No candidate matches (empty map) – default handler must be returned.
        String fallback = ClassUtilities.findClosest(String.class, Collections.emptyMap(), defaultHandler);
        assertEquals(defaultHandler, fallback);
    }
}
