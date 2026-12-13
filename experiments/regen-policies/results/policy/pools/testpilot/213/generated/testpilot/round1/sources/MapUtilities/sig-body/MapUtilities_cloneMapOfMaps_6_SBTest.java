package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_cloneMapOfMaps_6_SBTest {

    @Test
    public void testCloneMapOfMaps() {
        // ----- set up original map of maps -----
        Map<String, Map<Integer, String>> original = new LinkedHashMap<>();

        Map<Integer, String> inner1 = new LinkedHashMap<>();
        inner1.put(1, "one");
        inner1.put(2, "two");
        original.put("first", inner1);

        Map<Integer, String> inner2 = new LinkedHashMap<>();
        inner2.put(3, "three");
        original.put("second", inner2);

        // ----- mutable clone (immutable = false) -----
        Map<String, Map<Integer, String>> mutableClone = MapUtilities.cloneMapOfMaps(original, false);

        // outer map is a new instance
        assertNotSame("Outer map should be a new instance", original, mutableClone);
        // content equality
        assertEquals("Mutable clone should be equal to original", original, mutableClone);
        // inner maps are new instances
        assertNotSame("Inner map for key 'first' should be a new instance", original.get("first"), mutableClone.get("first"));
        assertNotSame("Inner map for key 'second' should be a new instance", original.get("second"), mutableClone.get("second"));

        // changes to original must NOT affect mutable clone
        original.get("first").put(4, "four");
        assertFalse("Mutable clone must not reflect changes made to original inner map",
                mutableClone.get("first").containsKey(4));

        // ----- immutable clone (immutable = true) -----
        Map<String, Map<Integer, String>> immutableClone = MapUtilities.cloneMapOfMaps(original, true);

        // outer map content equality
        assertEquals("Immutable clone should be equal to original", original, immutableClone);
        // outer map should be unmodifiable
        try {
            immutableClone.put("third", new HashMap<>());
            fail("Outer map should be unmodifiable when immutable flag is true");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // inner map should be unmodifiable wrapper around the original inner map
        Map<Integer, String> wrappedInner = immutableClone.get("first");
        try {
            wrappedInner.put(5, "five");
            fail("Inner map should be unmodifiable when immutable flag is true");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // modifications to the original inner map should be visible through the unmodifiable wrapper
        original.get("first").put(6, "six");
        assertEquals("six", immutableClone.get("first").get(6));
    }
}
