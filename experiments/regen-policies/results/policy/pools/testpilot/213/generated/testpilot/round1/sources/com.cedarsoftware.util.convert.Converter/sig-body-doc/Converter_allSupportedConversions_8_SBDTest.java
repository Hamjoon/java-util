package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;

import static org.junit.Assert.*;

public class Converter_allSupportedConversions_8_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // First call – obtain the conversion map
        Map<Class<?>, Set<Class<?>>> map1 = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", map1);
        assertTrue("The conversion map should be a SortedMap (TreeMap)", map1 instanceof SortedMap);
        assertFalse("The conversion map should contain at least one entry", map1.isEmpty());

        // Every source class must map to a non‑empty set of target classes
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : map1.entrySet()) {
            assertNotNull("Source class key must not be null", entry.getKey());
            Set<Class<?>> targets = entry.getValue();
            assertNotNull("Target set must not be null for source " + entry.getKey(), targets);
            assertFalse("Target set must not be empty for source " + entry.getKey(), targets.isEmpty());
        }

        // Verify that the keys are ordered alphabetically (TreeMap comparator)
        Iterator<Class<?>> keyIter = map1.keySet().iterator();
        if (keyIter.hasNext()) {
            String previous = keyIter.next().getName();
            while (keyIter.hasNext()) {
                String current = keyIter.next().getName();
                assertTrue(
                        "Keys should be sorted alphabetically: \"" + previous + "\" <= \"" + current + "\"",
                        previous.compareTo(current) <= 0
                );
                previous = current;
            }
        }

        // A second invocation should yield an equal map but a distinct instance
        Map<Class<?>, Set<Class<?>>> map2 = Converter.allSupportedConversions();
        assertEquals("Two successive calls must return equal maps", map1, map2);
        assertNotSame("Two successive calls must return different map instances", map1, map2);
    }
}
