package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_STest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Alpha", 10);
        ciMap.put("Beta", 20);

        // Retrieve the wrapped map twice and verify that the same instance is returned
        Map<String, Integer> wrappedFirst = ciMap.getWrappedMap();
        Map<String, Integer> wrappedSecond = ciMap.getWrappedMap();
        assertSame("getWrappedMap should return the same instance on repeated calls", wrappedFirst, wrappedSecond);
        assertNotNull("Wrapped map must not be null", wrappedFirst);

        // Verify that the wrapped map contains the same entries as the CaseInsensitiveMap
        assertEquals("Wrapped map should contain the entry added via CaseInsensitiveMap (Alpha)", Integer.valueOf(10), wrappedFirst.get("Alpha"));
        assertEquals("Wrapped map should contain the entry added via CaseInsensitiveMap (Beta)", Integer.valueOf(20), wrappedFirst.get("Beta"));

        // Verify case‑insensitivity through the CaseInsensitiveMap
        assertEquals("CaseInsensitiveMap should retrieve values irrespective of key case (alpha)", Integer.valueOf(10), ciMap.get("alpha"));
        assertEquals("CaseInsensitiveMap should retrieve values irrespective of key case (BETA)", Integer.valueOf(20), ciMap.get("BETA"));

        // Modify the wrapped map directly and ensure the changes are visible via the CaseInsensitiveMap
        wrappedFirst.put("Gamma", 30);
        assertEquals("Modification of the wrapped map must be reflected in the CaseInsensitiveMap (gamma)", Integer.valueOf(30), ciMap.get("GAMMA"));

        // Modify the CaseInsensitiveMap and ensure the wrapped map reflects the change
        ciMap.put("Delta", 40);
        assertTrue("Wrapped map must contain the key added via CaseInsensitiveMap (Delta)", wrappedFirst.containsKey("Delta"));
        assertEquals("Wrapped map must contain the correct value for the key added via CaseInsensitiveMap (Delta)", Integer.valueOf(40), wrappedFirst.get("Delta"));
    }
}
