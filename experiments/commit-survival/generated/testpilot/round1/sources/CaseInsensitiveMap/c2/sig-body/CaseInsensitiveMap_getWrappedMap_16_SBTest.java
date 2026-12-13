package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 */
public class CaseInsensitiveMap_getWrappedMap_16_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Create a case‑insensitive map and populate it via the public API.
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 10);
        ciMap.put("KeyTwo", 20);

        // Retrieve the internal wrapped map.
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null.
        assertNotNull("Wrapped map should not be null", wrapped);

        // It should contain the entries that were added through the CI map.
        assertTrue("Wrapped map should contain 'KeyOne'", wrapped.containsKey("KeyOne"));
        assertTrue("Wrapped map should contain 'KeyTwo'", wrapped.containsKey("KeyTwo"));
        assertEquals(Integer.valueOf(10), wrapped.get("KeyOne"));
        assertEquals(Integer.valueOf(20), wrapped.get("KeyTwo"));

        // The wrapped map should be the same instance on subsequent calls.
        assertSame("Subsequent calls must return the same wrapped map instance",
                wrapped, ciMap.getWrappedMap());

        // Adding an entry directly to the wrapped map must be visible through the CI map,
        // respecting case‑insensitivity.
        wrapped.put("NewKey", 30);
        assertEquals("Value added via wrapped map must be retrievable via CI map (case‑insensitive)",
                Integer.valueOf(30), ciMap.get("newkey"));

        // Conversely, adding via the CI map must be reflected in the wrapped map.
        ciMap.put("AnotherKey", 40);
        assertEquals("Value added via CI map must appear in wrapped map",
                Integer.valueOf(40), wrapped.get("AnotherKey"));
    }
}
