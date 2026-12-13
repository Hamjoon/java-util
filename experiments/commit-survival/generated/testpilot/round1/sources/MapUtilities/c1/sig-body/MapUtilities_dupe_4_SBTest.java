package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link MapUtilities#dupe(Map, boolean)}.
 */
public class MapUtilities_dupe_4_SBTest {

    @Test
    public void testDupe() {
        // --------------------------------------------------------------------
        // 1. Build an original map with two entries.
        // --------------------------------------------------------------------
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<String> intSet = new LinkedHashSet<>(Arrays.asList("1"));
        original.put(String.class, stringSet);
        original.put(Integer.class, intSet);

        // --------------------------------------------------------------------
        // 2. Duplicate with unmodifiable = false (mutable copy).
        // --------------------------------------------------------------------
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // The returned map must be a different instance.
        assertNotSame("Copy should be a new map instance", original, copy);
        // Same keys and size.
        assertEquals("Copy should have same size as original", original.size(), copy.size());
        assertTrue("Copy should contain all original keys", copy.keySet().containsAll(original.keySet()));

        // Each set must be a new instance but equal in content.
        for (Class<?> key : original.keySet()) {
            Set<String> origSet = original.get(key);
            Set<String> copySet = copy.get(key);
            assertNotSame("Set for key " + key + " should be a new instance", origSet, copySet);
            assertEquals("Set contents for key " + key + " should be equal", origSet, copySet);
        }

        // Mutating the original map or its sets must NOT affect the copy.
        original.put(Double.class, new LinkedHashSet<>(Arrays.asList("d")));
        stringSet.add("c");
        assertFalse("Copy must not see new key added to original", copy.containsKey(Double.class));
        assertFalse("Copy's set must not see element added to original set", copy.get(String.class).contains("c"));

        // Mutating the copy must NOT affect the original.
        copy.get(Integer.class).add("2");
        assertFalse("Original must not see element added to copy's set", original.get(Integer.class).contains("2"));

        // --------------------------------------------------------------------
        // 3. Duplicate with unmodifiable = true (immutable copy).
        // --------------------------------------------------------------------
        Map<Class<?>, Set<String>> unmodCopy = MapUtilities.dupe(original, true);

        // The map itself must be unmodifiable.
        try {
            unmodCopy.put(Long.class, new LinkedHashSet<>(Arrays.asList("l")));
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // Each set inside the map must also be unmodifiable.
        Set<String> unmodSet = unmodCopy.get(String.class);
        try {
            unmodSet.add("x");
            fail("Expected UnsupportedOperationException when modifying unmodifiable set");
        } catch (UnsupportedOperationException ignored) {
        }

        // Content of the unmodifiable copy must match the original at the time of copying.
        assertEquals("Unmodifiable copy should have same size as original", original.size(), unmodCopy.size());
        for (Class<?> key : original.keySet()) {
            assertThat("Contents for key " + key + " must match",
                    unmodCopy.get(key),
                    Matchers.containsInAnyOrder(original.get(key).toArray()));
        }
    }
}
