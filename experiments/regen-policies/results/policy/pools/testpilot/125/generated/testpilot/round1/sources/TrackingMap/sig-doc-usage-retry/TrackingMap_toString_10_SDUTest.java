package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#toString()} implementation.
 */
public class TrackingMap_toString_10_SDUTest {

    @Test
    public void testToString() {
        // 1. Empty map should produce "{}"
        TrackingMap<String, Integer> emptyMap = new TrackingMap<String, Integer>();
        String emptyStr = emptyMap.toString();
        assertNotNull("toString() must not return null for an empty map", emptyStr);
        assertEquals("Empty map string representation should be {}", "{}", emptyStr);

        // 2. Populate the map with a few entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        String str = map.toString();
        assertNotNull("toString() must not return null for a populated map", str);
        // The exact order is not guaranteed, so we check for the presence of each entry
        assertTrue("String representation must contain entry alpha=1", str.contains("alpha=1"));
        assertTrue("String representation must contain entry beta=2", str.contains("beta=2"));
        assertTrue("String representation must contain entry gamma=3", str.contains("gamma=3"));
        // It should start with '{' and end with '}'
        assertTrue("String representation should start with '{'", str.startsWith("{"));
        assertTrue("String representation should end with '}'", str.endsWith("}"));

        // 3. Remove an entry and verify the string updates accordingly
        map.remove("beta");
        String afterRemoval = map.toString();
        assertFalse("String representation must not contain removed entry beta=2", afterRemoval.contains("beta=2"));
        // Remaining entries must still be present
        assertTrue(afterRemoval.contains("alpha=1"));
        assertTrue(afterRemoval.contains("gamma=3"));
    }
}
