package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_STest {

    @Test
    public void testGetWrappedMap() {
        // Create an empty CaseInsensitiveMap
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();

        // Retrieve the wrapped map and verify basic contract
        Map<String, Integer> wrapped = ciMap.getWrappedMap();
        assertNotNull("Wrapped map should not be null", wrapped);
        assertTrue("Wrapped map should be empty initially", wrapped.isEmpty());

        // Verify that the same instance is returned on subsequent calls
        Map<String, Integer> wrappedAgain = ciMap.getWrappedMap();
        assertSame("Subsequent calls must return the same wrapped map instance", wrapped, wrappedAgain);

        // Put an entry via the CaseInsensitiveMap and ensure it appears in the wrapped map
        ciMap.put("KeyOne", 1);
        assertEquals("Wrapped map should contain one entry after put", 1, wrapped.size());
        assertTrue("Wrapped map should contain the original key", wrapped.containsKey("KeyOne"));
        assertEquals("Value in wrapped map must match the one put via ciMap", Integer.valueOf(1), wrapped.get("KeyOne"));

        // Put an entry directly into the wrapped map and verify CaseInsensitiveMap sees it (case‑insensitively)
        wrapped.put("AnotherKey", 2);
        assertEquals("ciMap should see the entry added directly to the wrapped map", Integer.valueOf(2), ciMap.get("anotherkey"));
        assertEquals("ciMap should see the entry added directly to the wrapped map with original case", Integer.valueOf(2), ciMap.get("AnotherKey"));
    }
}
