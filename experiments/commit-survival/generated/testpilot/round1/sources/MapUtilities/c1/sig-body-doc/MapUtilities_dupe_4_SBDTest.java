package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_SBDTest {

    @Test
    public void testDupe() {
        // ----- arrange -----
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<String> integerSet = new LinkedHashSet<>(Collections.singleton("c"));
        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- act & assert (mutable copy) -----
        Map<Class<?>, Set<String>> mutableCopy = MapUtilities.dupe(original, false);

        // different map instance
        assertNotSame("Returned map should be a new instance", original, mutableCopy);
        // same content
        assertEquals("Map size should be equal", original.size(), mutableCopy.size());
        assertEquals("String.class entry should be equal", stringSet, mutableCopy.get(String.class));
        assertEquals("Integer.class entry should be equal", integerSet, mutableCopy.get(Integer.class));

        // modifications to original sets must not affect the copy
        stringSet.add("newElement");
        assertFalse("Mutable copy must not reflect changes to original set",
                mutableCopy.get(String.class).contains("newElement"));

        // modifications to copy's sets must not affect the original
        mutableCopy.get(Integer.class).add("d");
        assertFalse("Original set must not reflect changes to copy's set",
                integerSet.contains("d"));

        // ----- act & assert (unmodifiable copy) -----
        Map<Class<?>, Set<String>> unmodifiableCopy = MapUtilities.dupe(original, true);

        // different map instance
        assertNotSame("Unmodifiable map should be a new instance", original, unmodifiableCopy);
        // same content at the time of copying
        assertEquals("Map size should be equal", original.size(), unmodifiableCopy.size());
        assertEquals("String.class entry should be equal", stringSet, unmodifiableCopy.get(String.class));
        assertEquals("Integer.class entry should be equal", integerSet, unmodifiableCopy.get(Integer.class));

        // map itself must be unmodifiable
        try {
            unmodifiableCopy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // inner sets must be unmodifiable
        try {
            unmodifiableCopy.get(String.class).add("x");
            fail("Expected UnsupportedOperationException when modifying inner unmodifiable set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // further changes to original after dupe must not affect the unmodifiable copy
        integerSet.add("y");
        assertFalse("Unmodifiable copy must not reflect later changes to original set",
                unmodifiableCopy.get(Integer.class).contains("y"));
    }
}
