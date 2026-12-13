package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class MapUtilities_dupe_4_SBDTest {

    @Test
    public void testDupe() {
        // ----- arrange -----
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<String> integerSet = new LinkedHashSet<>(Collections.singleton("1"));
        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- act (mutable copy) -----
        Map<Class<?>, Set<String>> mutableCopy = MapUtilities.dupe(original, false);

        // ----- assert (content equality but distinct objects) -----
        assertNotSame("The returned map should be a new instance", original, mutableCopy);
        assertEquals("The returned map should contain the same entries", original, mutableCopy);
        for (Class<?> key : original.keySet()) {
            assertNotSame("Each Set value should be a new instance", original.get(key), mutableCopy.get(key));
        }

        // ----- act (unmodifiable copy) BEFORE any further changes -----
        Map<Class<?>, Set<String>> unmodCopy = MapUtilities.dupe(original, true);

        // ----- assert (unmodifiable map) -----
        assertThat("Result should be an unmodifiable map", unmodCopy, Matchers.instanceOf(Map.class));
        try {
            unmodCopy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying the unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- assert (unmodifiable inner sets) -----
        try {
            unmodCopy.get(String.class).add("x");
            fail("Expected UnsupportedOperationException when modifying an inner unmodifiable set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ----- modify original and ensure copies are unaffected -----
        original.get(String.class).add("c");

        // mutable copy must not reflect the change
        assertFalse("Mutable copy must not reflect changes to the original set",
                mutableCopy.get(String.class).contains("c"));

        // unmodifiable copy must also not reflect the change (it should represent the state at duplication time)
        assertFalse("Unmodifiable copy must not contain modifications made after duplication",
                unmodCopy.get(String.class).contains("c"));
    }
}
