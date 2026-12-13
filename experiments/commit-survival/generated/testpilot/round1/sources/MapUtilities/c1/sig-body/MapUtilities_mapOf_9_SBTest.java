package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_9_SBTest {

    @Test
    public void testMapOf() {
        // Arrange
        String k1 = "firstKey";
        String v1 = "firstValue";
        String k2 = "secondKey";
        String v2 = "secondValue";

        // Act
        Map<String, String> map = MapUtilities.mapOf(k1, v1, k2, v2);

        // Assert size and contents
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("Value for first key should match", v1, map.get(k1));
        assertEquals("Value for second key should match", v2, map.get(k2));

        // Assert insertion order is preserved (LinkedHashMap semantics)
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue("Map should have a first entry", it.hasNext());
        Map.Entry<String, String> first = it.next();
        assertEquals("First entry key order incorrect", k1, first.getKey());
        assertEquals("First entry value order incorrect", v1, first.getValue());
        assertTrue("Map should have a second entry", it.hasNext());
        Map.Entry<String, String> second = it.next();
        assertEquals("Second entry key order incorrect", k2, second.getKey());
        assertEquals("Second entry value order incorrect", v2, second.getValue());
        assertFalse("No more entries should be present", it.hasNext());

        // Assert the map is unmodifiable
        try {
            map.put("newKey", "newValue");
            fail("Expected UnsupportedOperationException when attempting to modify the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove(k1);
            fail("Expected UnsupportedOperationException when attempting to remove from the map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Additional sanity check using Hamcrest matcher
        assertThat("Map should contain the expected keys", map.keySet(),
                Matchers.contains(k1, k2));
    }
}
