package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_SDTest {

    @Test
    public void testDupe() {
        // ----- prepare original map -----
        Map<Class<?>, Set<String>> original = new HashMap<>();

        Set<String> stringSet = new HashSet<>(Arrays.asList("alpha", "beta"));
        Set<String> integerSet = new HashSet<>(Collections.singletonList("one"));

        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- duplicate without unmodifiable flag -----
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // map must be a different instance
        assertNotSame("Duplicated map should be a new instance", original, copy);
        // same size and same keys
        assertEquals("Duplicated map should contain the same number of entries", original.size(), copy.size());
        assertTrue("Duplicated map should contain all original keys", copy.keySet().containsAll(original.keySet()));

        // each value set must be equal but not the same reference
        for (Class<?> key : original.keySet()) {
            Set<String> originalSet = original.get(key);
            Set<String> copiedSet = copy.get(key);
            assertNotSame("Value set for key " + key + " should be a new instance", originalSet, copiedSet);
            assertEquals("Value set for key " + key + " should be equal", originalSet, copiedSet);
        }

        // modifications to original must not affect the copy
        stringSet.add("gamma");
        assertFalse("Copy must not reflect changes made to original set after duplication",
                copy.get(String.class).contains("gamma"));
        // modifications to copy must not affect original
        copy.get(Integer.class).add("two");
        assertFalse("Original must not reflect changes made to copy set after duplication",
                original.get(Integer.class).contains("two"));

        // ----- duplicate with unmodifiable flag -----
        Map<Class<?>, Set<String>> unmodCopy = MapUtilities.dupe(original, true);

        // map should be unmodifiable
        try {
            unmodCopy.put(Double.class, new HashSet<>(Collections.singletonList("pi")));
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each inner set should also be unmodifiable (the typical contract of MapUtilities.dupe)
        for (Map.Entry<Class<?>, Set<String>> entry : unmodCopy.entrySet()) {
            try {
                entry.getValue().add("newElement");
                fail("Expected UnsupportedOperationException when modifying unmodifiable set for key " + entry.getKey());
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }
    }
}
