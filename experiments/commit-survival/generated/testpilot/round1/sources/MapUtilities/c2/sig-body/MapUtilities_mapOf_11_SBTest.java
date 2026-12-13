package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_mapOf_11_SBTest {

    @Test
    public void testMapOf() {
        // Create a map with four distinct entries
        Map<String, Integer> map = MapUtilities.mapOf(
                "first", 1,
                "second", 2,
                "third", 3,
                "fourth", 4);

        // 1. Verify size and content
        assertEquals("Map should contain exactly 4 entries", 4, map.size());
        assertEquals(Integer.valueOf(1), map.get("first"));
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(Integer.valueOf(3), map.get("third"));
        assertEquals(Integer.valueOf(4), map.get("fourth"));

        // 2. Verify iteration order is the insertion order (LinkedHashMap semantics)
        List<String> expectedOrder = Arrays.asList("first", "second", "third", "fourth");
        List<String> actualOrder = new ArrayList<>(map.keySet());
        assertEquals("Iteration order should follow insertion order", expectedOrder, actualOrder);

        // 3. Verify the map is unmodifiable
        try {
            map.put("extra", 5);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 4. Verify that null keys and values are accepted (the method does not forbid them)
        Map<String, String> nullMap = MapUtilities.mapOf(
                null, "nullKey",
                "nullValue", null,
                "bothNull", null,
                "normal", "value");

        assertEquals("nullKey", nullMap.get(null));
        assertNull(nullMap.get("nullValue"));
        assertNull(nullMap.get("bothNull"));
        assertEquals("value", nullMap.get("normal"));
        // order check with null key included
        List<String> expectedNullOrder = Arrays.asList(null, "nullValue", "bothNull", "normal");
        List<String> actualNullOrder = new ArrayList<>(nullMap.keySet());
        assertEquals("Order with null key should be preserved", expectedNullOrder, actualNullOrder);
    }
}
