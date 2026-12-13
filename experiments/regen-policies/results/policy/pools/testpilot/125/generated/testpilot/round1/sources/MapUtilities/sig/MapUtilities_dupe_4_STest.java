package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_STest {

    @Test
    public void testDupe() {
        // ----- prepare original map -----
        Map<Class<?>, Set<String>> original = new HashMap<>();
        Set<String> stringSet = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> integerSet = new HashSet<>(Collections.singleton("c"));
        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- dupe with unmodifiable = false -----
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // map instance must be different
        assertNotSame("Returned map should be a new instance", original, copy);
        // same number of entries
        assertEquals("Returned map should have same size", original.size(), copy.size());

        // each entry's set must be a new instance but contain same elements
        for (Class<?> key : original.keySet()) {
            Set<String> origSet = original.get(key);
            Set<String> copySet = copy.get(key);
            assertNotNull("Copy must contain key " + key, copySet);
            assertNotSame("Set for key " + key + " must be a new instance", origSet, copySet);
            assertEquals("Set contents must be equal for key " + key, origSet, copySet);
        }

        // modifications to original must not affect copy
        original.get(String.class).add("d");
        assertFalse("Copy's set must not see changes made to original", copy.get(String.class).contains("d"));

        // modifications to copy must not affect original
        copy.get(Integer.class).remove("c");
        assertTrue("Original's set must not see changes made to copy", original.get(Integer.class).contains("c"));

        // ----- dupe with unmodifiable = true -----
        Map<Class<?>, Set<String>> unmod = MapUtilities.dupe(original, true);

        // map should be unmodifiable
        try {
            unmod.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each inner set should also be unmodifiable
        for (Set<String> set : unmod.values()) {
            try {
                set.add("x");
                fail("Expected UnsupportedOperationException when modifying unmodifiable set");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }
    }
}
