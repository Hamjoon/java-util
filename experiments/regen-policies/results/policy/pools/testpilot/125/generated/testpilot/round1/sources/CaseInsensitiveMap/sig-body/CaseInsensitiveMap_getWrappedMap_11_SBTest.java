package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 */
public class CaseInsensitiveMap_getWrappedMap_11_SBTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Key", "Value");

        // Retrieve the wrapped map
        Map<String, String> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null
        assertNotNull("Wrapped map should not be null", wrapped);

        // It must contain the entry we added via the CaseInsensitiveMap
        assertEquals("Wrapped map should contain one entry", 1, wrapped.size());
        assertEquals("Value", wrapped.get("Key"));
        assertTrue("Wrapped map should contain the key \"Key\"", wrapped.containsKey("Key"));

        // Modifying the wrapped map should be reflected in the CaseInsensitiveMap
        wrapped.put("Another", "SecondValue");
        assertEquals("SecondValue", ciMap.get("Another"));
        assertTrue("CaseInsensitiveMap should now contain the new key", ciMap.containsKey("Another"));

        // Conversely, modifications via the CaseInsensitiveMap should be visible in the wrapped map
        ciMap.put("Third", "ThirdValue");
        assertEquals("ThirdValue", wrapped.get("Third"));
        assertTrue("Wrapped map should now contain the new key added via CaseInsensitiveMap", wrapped.containsKey("Third"));

        // Verify case‑insensitivity through the wrapped map (the wrapped map itself is case‑sensitive,
        // but the CaseInsensitiveMap view should still work)
        assertEquals("Value", ciMap.get("key")); // lower‑case lookup works on the CI map
    }
}
