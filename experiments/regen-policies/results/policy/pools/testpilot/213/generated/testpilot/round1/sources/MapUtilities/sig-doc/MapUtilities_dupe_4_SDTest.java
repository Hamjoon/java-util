package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class MapUtilities_dupe_4_SDTest {

    @Test
    public void testDupe() {
        // ----- arrange -----
        Map<Class<?>, Set<String>> original = new HashMap<>();

        Set<String> stringSet = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> integerSet = new HashSet<>(Arrays.asList("1", "2"));

        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- act (mutable copy) -----
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // ----- assert (copy is a deep duplicate) -----
        assertNotSame("The returned map should be a new instance", original, copy);
        assertEquals("Map size should be preserved", original.size(), copy.size());

        for (Class<?> key : original.keySet()) {
            Set<String> originalSet = original.get(key);
            Set<String> copySet = copy.get(key);

            assertNotSame("Each Set value should be a new instance", originalSet, copySet);
            assertEquals("Set contents should be equal", originalSet, copySet);
        }

        // changes to original must not affect copy
        original.get(String.class).add("c");
        assertFalse("Copy must not see modifications made to original", copy.get(String.class).contains("c"));

        // changes to copy must not affect original
        copy.get(Integer.class).add("3");
        assertFalse("Original must not see modifications made to copy", original.get(Integer.class).contains("3"));

        // ----- act (unmodifiable copy) -----
        Map<Class<?>, Set<String>> unmod = MapUtilities.dupe(original, true);

        // ----- assert (map is unmodifiable) -----
        try {
            unmod.put(Double.class, new HashSet<>());
            fail("Map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- assert (sets inside map are also unmodifiable) -----
        try {
            unmod.get(String.class).add("x");
            fail("Set inside unmodifiable map should be unmodifiable and throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // also verify that the unmodifiable view reflects the current state of the original at copy time
        Set<String> expectedStringSet = new HashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals("Unmodifiable map should contain the snapshot of original at copy time",
                expectedStringSet, unmod.get(String.class));
    }
}
