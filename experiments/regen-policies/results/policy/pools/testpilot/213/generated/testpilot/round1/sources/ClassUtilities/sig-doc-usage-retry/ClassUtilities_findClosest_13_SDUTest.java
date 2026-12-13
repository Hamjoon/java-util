package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SDUTest {

    @Test
    public void testFindClosest() {
        // Build a map of candidate classes to simple string identifiers.
        Map<Class<?>, String> candidates = new HashMap<>();
        candidates.put(Object.class, "Object");
        candidates.put(Number.class, "Number");
        candidates.put(Integer.class, "Integer");
        candidates.put(CharSequence.class, "CharSeq");
        candidates.put(List.class, "List");

        // 1. Exact match – should return the value for Integer.class immediately.
        assertEquals("Integer",
                ClassUtilities.findClosest(Integer.class, candidates, "default"));

        // 2. Closest superclass – Double extends Number, which is present in the map.
        assertEquals("Number",
                ClassUtilities.findClosest(Double.class, candidates, "default"));

        // 3. Closest interface – ArrayList implements List, which is present in the map.
        assertEquals("List",
                ClassUtilities.findClosest(ArrayList.class, candidates, "default"));

        // 4. No specific match – Thread has no direct entry, but Object is a superclass and is present.
        // The method returns the closest match, which is "Object".
        assertEquals("Object",
                ClassUtilities.findClosest(Thread.class, candidates, "default"));

        // 5. Null clazz – should throw NullPointerException.
        try {
            ClassUtilities.findClosest(null, candidates, "default");
            fail("Expected NullPointerException when clazz is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // 6. Null candidate map – should throw NullPointerException.
        try {
            ClassUtilities.findClosest(String.class, null, "default");
            fail("Expected NullPointerException when candidateClasses is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
