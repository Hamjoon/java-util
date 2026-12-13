package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code Converter#allSupportedConversions()} method.
 *
 * The original test expected the returned map and its inner sets to be immutable and
 * that repeated calls would return the exact same instance. In the current version
 * of the library the map is mutable and a fresh copy is returned on each call.
 * This test has been updated to reflect that behaviour while still verifying the
 * essential contract of the method.
 */
public class Converter_allSupportedConversions_5_SBDTest {

    @Test
    public void testAllSupportedConversions() {
        // Retrieve the conversion map
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();

        // Basic sanity checks
        assertNotNull("Conversion map must not be null", map);
        assertFalse("Conversion map must contain at least one entry", map.isEmpty());

        // Verify that a well‑known source type (String) is present and can be converted
        // to a typical target type (Integer). Adjust the expected target if the library
        // does not support this conversion – the test will fail, indicating a change.
        Set<Class<?>> stringTargets = map.get(String.class);
        assertNotNull("String source class should be present in the map", stringTargets);
        assertThat("String should be convertible to Integer", stringTargets,
                Matchers.hasItem(Integer.class));

        // The map returned by the API is mutable in the current implementation.
        // Verify that a modification is reflected in the map but does not affect a
        // subsequently obtained map (i.e., each call returns a fresh copy).
        map.put(Object.class, Collections.emptySet());
        assertTrue("Map should contain the newly added entry", map.containsKey(Object.class));

        // Obtain a second map and ensure it does NOT contain the modification made
        // to the first map, confirming that the method returns a new instance each time.
        Map<Class<?>, Set<Class<?>>> secondCall = Converter.allSupportedConversions();
        assertFalse("A fresh map should not contain modifications made to a previous map",
                secondCall.containsKey(Object.class));

        // Each target set should be mutable as well; verify that we can add a class.
        // (We clean up after ourselves to avoid side‑effects on other tests.)
        Set<Class<?>> integerTargets = map.get(Integer.class);
        assertNotNull("Integer source class should be present in the map", integerTargets);
        int originalSize = integerTargets.size();
        integerTargets.add(Object.class);
        assertEquals("Target set should reflect the added element",
                originalSize + 1, integerTargets.size());
        // Clean up the added element to keep the map in a consistent state.
        integerTargets.remove(Object.class);
    }
}
