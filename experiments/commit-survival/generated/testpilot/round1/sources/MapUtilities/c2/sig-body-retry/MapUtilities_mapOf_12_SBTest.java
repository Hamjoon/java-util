package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class MapUtilities_mapOf_12_SBTest {

    @Test
    public void testMapOf() {
        // Prepare keys and values, including a duplicate key and null entries
        String k1 = "first";
        String k2 = "second";
        String k3 = "first"; // duplicate of k1, later value should win
        String k4 = null;    // null key
        String k5 = "fifth";

        Integer v1 = 1;
        Integer v2 = 2;
        Integer v3 = 3;      // value for duplicate key
        Integer v4 = null;   // null value
        Integer v5 = 5;

        // Call the method under test
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);

        // 1. Verify the map is unmodifiable
        try {
            result.put("newKey", 99);
            fail("Expected UnsupportedOperationException when modifying the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. Verify size (duplicate key should be collapsed)
        // After collapsing the duplicate key, we have 4 distinct entries:
        // k1/k3, k2, null key, and k5.
        assertEquals("Map should contain 4 entries (duplicate key collapsed)", 4, result.size());

        // 3. Verify that the duplicate key holds the later value (v3)
        assertEquals("Duplicate key should map to the later value", v3, result.get(k1));

        // 4. Verify null key and null value handling
        assertTrue("Map should contain the null key", result.containsKey(null));
        assertNull("Value for null key should be null", result.get(null));
        assertTrue("Map should contain a null value for key 'first' after duplicate handling", result.containsValue(v3));

        // 5. Verify insertion order is preserved (LinkedHashMap order)
        // Expected order: k1 (with v3), k2, null key, k5
        assertThat("Insertion order should be preserved", result.entrySet(), contains(
                allOf(hasProperty("key", is(k1)), hasProperty("value", is(v3))),
                allOf(hasProperty("key", is(k2)), hasProperty("value", is(v2))),
                allOf(hasProperty("key", nullValue()), hasProperty("value", nullValue())),
                allOf(hasProperty("key", is(k5)), hasProperty("value", is(v5)))
        ));

        // 6. Verify all expected key/value pairs are present
        assertEquals("Value for key 'first' should be the later one (v3)", v3, result.get(k1));
        assertEquals(v2, result.get(k2));
        assertEquals(v4, result.get(null));
        assertEquals(v5, result.get(k5));
    }
}
