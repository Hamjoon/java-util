package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_STest {

    @Test
    public void testDupe() {
        // ----- arrange -----
        Map<Class<?>, Set<Integer>> original = new HashMap<>();
        Set<Integer> originalSet = new HashSet<>(Arrays.asList(1, 2, 3));
        original.put(String.class, originalSet);
        original.put(Integer.class, new HashSet<>(Collections.singletonList(42)));

        // ----- act (mutable copy) -----
        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, false);

        // ----- assert (structure) -----
        assertNotSame("Returned map should be a new instance", original, copy);
        assertEquals("Returned map should contain the same entries", original, copy);
        assertNotSame("Each Set value should be a new instance",
                original.get(String.class), copy.get(String.class));
        assertNotSame("Each Set value should be a new instance",
                original.get(Integer.class), copy.get(Integer.class));

        // ----- mutate original and ensure copy is unaffected -----
        originalSet.add(99);
        assertFalse("Copy's set must not reflect changes to the original set",
                copy.get(String.class).contains(99));

        // ----- act (unmodifiable copy) -----
        Map<Class<?>, Set<Integer>> unmodCopy = MapUtilities.dupe(original, true);

        // ----- assert (unmodifiable map) -----
        try {
            unmodCopy.put(Double.class, new HashSet<>());
            fail("Map should be unmodifiable when flag is true");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- assert (unmodifiable inner sets) -----
        try {
            unmodCopy.get(String.class).add(123);
            fail("Inner Set should be unmodifiable when flag is true");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- sanity check: original still mutable -----
        original.get(Integer.class).add(777);
        assertTrue("Original map must still be mutable", original.get(Integer.class).contains(777));
    }
}
