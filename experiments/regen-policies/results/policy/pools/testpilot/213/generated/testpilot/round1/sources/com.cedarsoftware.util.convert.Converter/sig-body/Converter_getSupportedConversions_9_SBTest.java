package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Iterator;

import static org.junit.Assert.*;

public class Converter_getSupportedConversions_9_SBTest {

    @Test
    public void testGetSupportedConversions() {
        // First call – obtain the map
        Map<String, java.util.Set<String>> first = Converter.getSupportedConversions();
        assertNotNull("The returned map must not be null", first);
        assertTrue("The returned map should be a SortedMap (TreeMap)", first instanceof SortedMap);
        assertTrue("The returned map should be a TreeMap", first.getClass() == TreeMap.class);

        // Second call – obtain another map instance
        Map<String, java.util.Set<String>> second = Converter.getSupportedConversions();
        assertNotNull("The second returned map must not be null", second);
        assertTrue("The second map should also be a TreeMap", second instanceof SortedMap);
        assertTrue("The second map should be a TreeMap", second.getClass() == TreeMap.class);

        // The two maps must be different objects but equal in content
        assertNotSame("Two calls must return different map instances", first, second);
        assertEquals("Both maps must contain the same entries", first, second);

        // Verify that the keys are sorted according to natural ordering
        Iterator<String> it = first.keySet().iterator();
        if (it.hasNext()) {
            String previous = it.next();
            while (it.hasNext()) {
                String current = it.next();
                // natural ordering: previous <= current
                assertTrue(
                    "Keys must be sorted in natural order: \"" + previous + "\" should be <= \"" + current + "\"",
                    previous.compareTo(current) <= 0
                );
                previous = current;
            }
        }

        // Ensure that the map is mutable (adding a dummy entry does not affect a fresh call)
        int originalSize = first.size();
        first.put("dummyKeyForTest", java.util.Collections.emptySet());
        assertEquals("Map size should increase after adding a new entry", originalSize + 1, first.size());

        // A fresh call must not contain the dummy entry, proving that each call returns a new copy
        Map<String, java.util.Set<String>> fresh = Converter.getSupportedConversions();
        assertFalse("A new map instance must not contain the dummy entry added to the previous map",
                fresh.containsKey("dummyKeyForTest"));
    }
}
