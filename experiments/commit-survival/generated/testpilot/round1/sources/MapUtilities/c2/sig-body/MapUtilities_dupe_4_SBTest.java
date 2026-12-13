package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilities_dupe_4_SBTest {

    @Test
    public void testDupe() {
        // Prepare original map with mutable sets
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> setA = new LinkedHashSet<>(Arrays.asList("a1", "a2"));
        Set<String> setB = new LinkedHashSet<>(Collections.singletonList("b1"));
        original.put(String.class, setA);
        original.put(Integer.class, setB);

        // ---- Test mutable copy (unmodifiable = false) ----
        Map<Class<?>, Set<String>> mutableCopy = MapUtilities.dupe(original, false);

        // The copy should be a different map instance
        assertNotSame(original, mutableCopy);
        // The copy should contain the same keys
        assertThat(mutableCopy.keySet(), contains(String.class, Integer.class));
        // The sets inside should be equal but not the same instances
        assertNotSame(setA, mutableCopy.get(String.class));
        assertNotSame(setB, mutableCopy.get(Integer.class));
        assertEquals(setA, mutableCopy.get(String.class));
        assertEquals(setB, mutableCopy.get(Integer.class));

        // Modifying the original sets must NOT affect the copy
        setA.add("a3");
        setB.add("b2");
        assertFalse(mutableCopy.get(String.class).contains("a3"));
        assertFalse(mutableCopy.get(Integer.class).contains("b2"));

        // The mutable copy should allow modifications
        mutableCopy.put(Double.class, new HashSet<>(Arrays.asList("d1")));
        assertTrue(mutableCopy.containsKey(Double.class));
        mutableCopy.get(String.class).add("a4");
        assertTrue(mutableCopy.get(String.class).contains("a4"));

        // ---- Test unmodifiable copy (unmodifiable = true) ----
        Map<Class<?>, Set<String>> unmodCopy = MapUtilities.dupe(original, true);

        // The copy should be a different map instance and unmodifiable
        assertNotSame(original, unmodCopy);
        try {
            unmodCopy.put(Float.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The sets inside should be unmodifiable
        Set<String> unmodSetA = unmodCopy.get(String.class);
        assertNotNull(unmodSetA);
        try {
            unmodSetA.add("shouldFail");
            fail("Expected UnsupportedOperationException when modifying unmodifiable set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The unmodifiable copy must reflect the state of the original at copy time,
        // not the later modifications we performed on the original sets.
        assertFalse(unmodCopy.get(String.class).contains("a3"));
        assertFalse(unmodCopy.get(Integer.class).contains("b2"));
        // It should still contain the original elements
        assertThat(unmodCopy.get(String.class), containsInAnyOrder("a1", "a2"));
        assertThat(unmodCopy.get(Integer.class), contains("b1"));
    }
}
