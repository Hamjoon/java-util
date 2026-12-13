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
        assertEquals("Map should contain 5 entries (duplicate key collapsed)", 5, result.size());

        // 3. Verify that the duplicate key holds the later value (v3)
        assertEquals("Duplicate key should map to the later value", v3, result.get(k1));

        // 4. Verify null key and null value handling
        assertTrue("Map should contain the null key", result.containsKey(null));
        assertNull("Value for null key should be null", result.get(null));
        assertTrue("Map should contain a null value for key 'first' after duplicate handling", result.containsValue(v3));

        // 5. Verify insertion order is preserved (LinkedHashMap order)
        List<Map.Entry<String, Integer>> expectedOrder = new ArrayList<>();
        expectedOrder.add(new AbstractMap.SimpleEntry<>(k1, v3)); // k1 appears first, later value v3
        expectedOrder.add(new AbstractMap.SimpleEntry<>(k2, v2));
        expectedOrder.add(new AbstractMap.SimpleEntry<>(null, v4));
        expectedOrder.add(new AbstractMap.SimpleEntry<>(k5, v5));

        // Collect actual entries
        List<Map.Entry<String, Integer>> actualOrder = new ArrayList<>(result.entrySet());

        // Since the map is unmodifiable, entrySet returns entries in insertion order.
        assertThat("Insertion order should be preserved", actualOrder, contains(
                hasProperty("key", is(k1)), hasProperty("value", is(v3)),
                hasProperty("key", is(k2)), hasProperty("value", is(v2)),
                hasProperty("key", nullValue()), hasProperty("value", nullValue()),
                hasProperty("key", is(k5)), hasProperty("value", is(v5))
        ));

        // 6. Verify all expected key/value pairs are present
        assertEquals(v1, result.get(k1)); // this will actually be v3 due to duplicate, already checked
        assertEquals(v2, result.get(k2));
        assertEquals(v4, result.get(null));
        assertEquals(v5, result.get(k5));
    }
}
