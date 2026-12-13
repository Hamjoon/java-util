package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_getWrappedMap_11_SBUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it with a few entries
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 10);
        ciMap.put("KEYTWO", 20);
        ciMap.put("keyThree", 30);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null and must be the same instance on repeated calls
        assertNotNull("Wrapped map should not be null", wrapped);
        assertSame("Wrapped map should be the same instance on repeated calls",
                wrapped, ciMap.getWrappedMap());

        // The wrapped map should contain the same number of entries
        assertEquals("Wrapped map should contain three entries", 3, wrapped.size());

        // Keys in the wrapped map are stored in a normalized (lower‑case) form
        assertTrue("Wrapped map should contain normalized key 'keyone'", wrapped.containsKey("keyone"));
        assertTrue("Wrapped map should contain normalized key 'keytwo'", wrapped.containsKey("keytwo"));
        assertTrue("Wrapped map should contain normalized key 'keythree'", wrapped.containsKey("keythree"));

        // Values must match what was put into the CaseInsensitiveMap
        assertEquals(Integer.valueOf(10), wrapped.get("keyone"));
        assertEquals(Integer.valueOf(20), wrapped.get("keytwo"));
        assertEquals(Integer.valueOf(30), wrapped.get("keythree"));

        // Modifying the wrapped map must be reflected in the CaseInsensitiveMap
        wrapped.put("NEWKEY", 40);
        // The CaseInsensitiveMap should see the new entry (case‑insensitively)
        assertEquals(Integer.valueOf(40), ciMap.get("newkey"));
        assertEquals(Integer.valueOf(40), ciMap.get("NEWKEY"));
        // The size of both maps must stay in sync
        assertEquals(wrapped.size(), ciMap.size());
    }
}
