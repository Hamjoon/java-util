package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 *
 * The original test assumed that the wrapped map kept the original key case.
 * In the actual {@code CaseInsensitiveMap} implementation keys are normalised
 * to lower‑case before being stored in the wrapped map.  This test has been
 * updated to reflect that behaviour.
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

        // The wrapped map stores keys in lower‑case.
        assertTrue("Wrapped map should contain lower‑case 'keyone'", wrapped.containsKey("keyone"));
        assertTrue("Wrapped map should contain lower‑case 'keytwo'", wrapped.containsKey("keytwo"));
        assertEquals(Integer.valueOf(10), wrapped.get("keyone"));
        assertEquals(Integer.valueOf(20), wrapped.get("keytwo"));

        // The wrapped map should be the same instance on subsequent calls.
        assertSame("Subsequent calls must return the same wrapped map instance",
                wrapped, ciMap.getWrappedMap());

        // Adding an entry directly to the wrapped map must be visible through the CI map,
        // respecting case‑insensitivity.  Use a lower‑case key because the wrapped map
        // normalises keys to lower‑case.
        wrapped.put("newkey", 30);
        assertEquals("Value added via wrapped map must be retrievable via CI map (case‑insensitive)",
                Integer.valueOf(30), ciMap.get("NewKey"));
        assertEquals("Value added via wrapped map must be retrievable via CI map (case‑insensitive)",
                Integer.valueOf(30), ciMap.get("newkey"));

        // Conversely, adding via the CI map must be reflected in the wrapped map
        // (the key will appear in lower‑case form).
        ciMap.put("AnotherKey", 40);
        assertEquals("Value added via CI map must appear in wrapped map (lower‑case key)",
                Integer.valueOf(40), wrapped.get("anotherkey"));
        // The original mixed‑case key should not be present.
        assertFalse("Wrapped map should not contain the original mixed‑case key",
                wrapped.containsKey("AnotherKey"));
    }
}
