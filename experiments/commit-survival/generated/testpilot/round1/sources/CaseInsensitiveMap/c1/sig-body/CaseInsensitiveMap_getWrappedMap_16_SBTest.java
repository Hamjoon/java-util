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
        // Create a case‑insensitive map and add an entry using mixed case.
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("AbC", "value1");

        // Retrieve the underlying wrapped map.
        Map<String, String> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null and must be the same instance on repeated calls.
        assertNotNull("Wrapped map should not be null", wrapped);
        assertSame("Subsequent calls must return the same wrapped map instance", wrapped, ciMap.getWrappedMap());

        // The internal map stores keys in a normalized (lower‑case) form.
        // Verify that the normalized key is present and maps to the correct value.
        assertTrue("Wrapped map should contain the lower‑case key", wrapped.containsKey("abc"));
        assertEquals("Wrapped map should return the correct value for the lower‑case key",
                "value1", wrapped.get("abc"));

        // Modify the wrapped map directly and ensure the changes are reflected in the
        // CaseInsensitiveMap, respecting case‑insensitivity.
        wrapped.put("def", "value2");
        assertEquals("CaseInsensitiveMap should see the new entry added via the wrapped map",
                "value2", ciMap.get("DEF"));
        assertEquals("CaseInsensitiveMap should also retrieve the value using the original case",
                "value2", ciMap.get("def"));
    }
}
