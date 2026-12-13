package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The method delegates to {@link MapUtilities#mapToString(java.util.Map)}; therefore the
 * test verifies that the delegated string matches the map's own {@code toString()}
 * output for both empty and populated maps.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBUTest {

    @Test
    public void testToString() {
        // Create a concrete instance via an anonymous subclass (the class is abstract)
        // The abstract class requires a backing ConcurrentMap in its constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {};

        // 1. Empty map – the string should be exactly what MapUtilities produces (normally "{}")
        String emptyExpected = MapUtilities.mapToString(map);
        assertEquals("Empty map string representation differs", emptyExpected, map.toString());

        // 2. Populate the map with a normal entry and a null value (null‑safe maps allow null values)
        map.put("one", 1);
        map.put("two", null);
        map.put("three", 3);

        // Expected string from the utility method
        String populatedExpected = MapUtilities.mapToString(map);

        // Verify that the map's toString() delegates correctly
        assertEquals("Populated map string representation differs", populatedExpected, map.toString());

        // Additional sanity checks – ensure the string contains the expected key/value fragments
        String result = map.toString();
        assertThat(result, Matchers.containsString("one=1"));
        assertThat(result, Matchers.containsString("two=null"));
        assertThat(result, Matchers.containsString("three=3"));
    }
}
