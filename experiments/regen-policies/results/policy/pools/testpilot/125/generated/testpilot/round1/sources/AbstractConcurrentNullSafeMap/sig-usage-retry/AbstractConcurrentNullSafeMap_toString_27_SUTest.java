package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AbstractConcurrentNullSafeMap_toString_27_SUTest {

    @Test
    public void testToString() {
        // Create an instance of a concrete subclass of the abstract map.
        // Using an anonymous subclass allows us to instantiate it for testing.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {};

        // 1. Empty map should produce "{}"
        assertEquals("{}", map.toString());

        // 2. Populate the map and verify the string representation contains the entries
        map.put("a", 1);
        map.put("b", 2);
        String representation = map.toString();

        // Basic format checks
        assertThat(representation, Matchers.startsWith("{"));
        assertThat(representation, Matchers.endsWith("}"));

        // Both entries must appear (order is not guaranteed)
        assertThat(representation, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));

        // 3. Verify that null keys or values are rejected (the map is null‑safe)
        try {
            map.put(null, 3);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException ignored) {
        }

        try {
            map.put("c", null);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException ignored) {
        }

        // Ensure the map size is unchanged and the string representation is still correct
        assertEquals(2, map.size());
        String afterInvalidOps = map.toString();
        assertThat(afterInvalidOps, Matchers.allOf(
                Matchers.containsString("a=1"),
                Matchers.containsString("b=2")
        ));
    }
}
