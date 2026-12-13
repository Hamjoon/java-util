package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_SDTest {

    @Test
    public void testDupe() {
        // ----- set up original map -----
        Set<Object> stringSet = new HashSet<>(Arrays.asList("a", "b"));
        Set<Object> integerSet = new HashSet<>(Arrays.asList(1, 2));

        Map<Class<?>, Set<Object>> original = new HashMap<>();
        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- duplicate with mutable result -----
        Map<Class<?>, Set<Object>> copy = MapUtilities.dupe(original, false);

        // map itself is a new instance
        assertNotSame("Returned map should be a new instance", original, copy);
        // same keys
        assertEquals("Returned map should contain same number of entries", original.size(), copy.size());
        // each set is a new instance but equal in content
        for (Class<?> key : original.keySet()) {
            Set<Object> originalSet = original.get(key);
            Set<Object> copySet = copy.get(key);
            assertNotSame("Set for key " + key + " should be a new instance", originalSet, copySet);
            assertEquals("Set content for key " + key + " should be equal", originalSet, copySet);
        }

        // modifications to original should not affect the copy
        stringSet.add("c");
        assertFalse("Copy's set should not reflect changes to original", copy.get(String.class).contains("c"));

        // ----- duplicate with unmodifiable result -----
        Map<Class<?>, Set<Object>> unmodCopy = MapUtilities.dupe(original, true);

        // map should be unmodifiable
        try {
            unmodCopy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // each inner set should also be unmodifiable
        try {
            unmodCopy.get(String.class).add("d");
            fail("Expected UnsupportedOperationException when modifying unmodifiable inner set");
        } catch (UnsupportedOperationException ignored) {
        }

        // verify that the content is still correct
        assertEquals("Unmodifiable copy should retain original entries", original.size(), unmodCopy.size());
        for (Class<?> key : original.keySet()) {
            assertEquals("Content of unmodifiable copy should match original for key " + key,
                    original.get(key), unmodCopy.get(key));
        }
    }
}
