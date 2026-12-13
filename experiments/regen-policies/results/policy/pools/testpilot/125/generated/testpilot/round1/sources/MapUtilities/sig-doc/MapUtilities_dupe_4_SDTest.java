package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_SDTest {

    @Test
    public void testDupe() {
        // ----- prepare original map -----
        Map<Class<?>, Set<Object>> original = new HashMap<>();

        Set<String> stringSet = new HashSet<>(Arrays.asList("a", "b"));
        @SuppressWarnings("unchecked")
        Set<Object> stringSetObj = (Set<Object>) (Set<?>) stringSet;
        original.put(String.class, stringSetObj);

        Set<Integer> intSet = new HashSet<>(Arrays.asList(1, 2));
        @SuppressWarnings("unchecked")
        Set<Object> intSetObj = (Set<Object>) (Set<?>) intSet;
        original.put(Integer.class, intSetObj);

        // ----- duplicate without unmodifiable flag -----
        Map<Class<?>, Set<Object>> copy = MapUtilities.dupe(original, false);

        // map instance must be different
        assertNotSame("Duplicated map should be a new instance", original, copy);
        // same size and same keys
        assertEquals("Duplicated map should contain the same number of entries", original.size(), copy.size());
        assertTrue(copy.containsKey(String.class));
        assertTrue(copy.containsKey(Integer.class));

        // each value set must be a new instance but equal in content
        Set<Object> copiedStringSet = copy.get(String.class);
        Set<Object> copiedIntSet = copy.get(Integer.class);
        assertNotSame("Value set for String.class should be duplicated", stringSetObj, copiedStringSet);
        assertNotSame("Value set for Integer.class should be duplicated", intSetObj, copiedIntSet);
        assertEquals(stringSetObj, copiedStringSet);
        assertEquals(intSetObj, copiedIntSet);

        // modifications to original must not affect the copy
        stringSetObj.add("c");
        assertFalse("Copy must not reflect changes made to the original set", copiedStringSet.contains("c"));

        // ----- duplicate with unmodifiable flag -----
        Map<Class<?>, Set<Object>> unmodifiableCopy = MapUtilities.dupe(original, true);

        // map should be unmodifiable
        try {
            unmodifiableCopy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each value set should also be unmodifiable
        Set<Object> unmodIntSet = unmodifiableCopy.get(Integer.class);
        try {
            unmodIntSet.add(99);
            fail("Expected UnsupportedOperationException when modifying unmodifiable set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ensure the content is still the same as the original at the time of duplication
        assertEquals(intSetObj, unmodIntSet);
    }
}
