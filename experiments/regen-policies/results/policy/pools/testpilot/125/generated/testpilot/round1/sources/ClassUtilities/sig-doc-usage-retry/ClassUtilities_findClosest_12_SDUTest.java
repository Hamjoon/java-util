package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ClassUtilities_findClosest_12_SDUTest {

    @Test
    public void testFindClosest() {
        // Use a LinkedHashMap to guarantee deterministic iteration order.
        // CharSequence is placed before Object so that, when distances are equal,
        // the algorithm will pick the CharSequence entry (the expected “closest” match).
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(CharSequence.class, "charseq");
        candidates.put(Object.class, "object");
        candidates.put(Number.class, "number");
        candidates.put(Integer.class, "integer");
        candidates.put(List.class, "list");

        String defaultValue = "default";

        // 1. Exact match – should return the value for Integer.class immediately
        assertEquals("integer",
                ClassUtilities.findClosest(Integer.class, candidates, defaultValue));

        // 2. Subclass of Number – Double is not in the map, but its closest superclass (Number) is
        assertEquals("number",
                ClassUtilities.findClosest(Double.class, candidates, defaultValue));

        // 3. Class that implements an interface present in the map – ArrayList implements List
        assertEquals("list",
                ClassUtilities.findClosest(ArrayList.class, candidates, defaultValue));

        // 4. Class that implements CharSequence but has no closer superclass entry – String
        //    (Object is also a candidate, but CharSequence is a closer match)
        assertEquals("charseq",
                ClassUtilities.findClosest(String.class, candidates, defaultValue));

        // 5. No related class in the map – Thread has no entry, should return the default value
        assertEquals(defaultValue,
                ClassUtilities.findClosest(Thread.class, candidates, defaultValue));
    }
}
