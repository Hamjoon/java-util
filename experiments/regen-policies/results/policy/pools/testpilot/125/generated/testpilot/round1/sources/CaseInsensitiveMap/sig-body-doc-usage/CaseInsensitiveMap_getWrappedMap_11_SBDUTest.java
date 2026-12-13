package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 */
public class CaseInsensitiveMap_getWrappedMap_11_SBDUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("First", 10);
        ciMap.put("second", 20);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped1 = ciMap.getWrappedMap();
        assertNotNull("Wrapped map should not be null", wrapped1);
        assertEquals("Wrapped map should contain the same number of entries as the outer map",
                     ciMap.size(), wrapped1.size());

        // The same instance should be returned on subsequent calls
        Map<String, Integer> wrapped2 = ciMap.getWrappedMap();
        assertSame("Subsequent calls must return the same wrapped map instance", wrapped1, wrapped2);

        // Modifying the wrapped map must be reflected in the outer map (case‑insensitive)
        wrapped1.put("THIRD", 30);
        assertEquals("Outer map should see the entry added via the wrapped map (case‑insensitive key)",
                     Integer.valueOf(30), ciMap.get("third"));

        // Conversely, adding via the outer map must be visible in the wrapped map
        ciMap.put("FoUrTh", 40);
        assertTrue("Wrapped map should contain the key added via the outer map (internal key type may differ)",
                   wrapped1.containsKey("FoUrTh") || wrapped1.containsKey("fourth"));
        // Direct lookup using the original key string works because the wrapped map stores
        // CaseInsensitiveString objects that delegate equals() to case‑insensitive comparison.
        assertEquals(Integer.valueOf(40), wrapped1.get("FoUrTh"));
    }
}
