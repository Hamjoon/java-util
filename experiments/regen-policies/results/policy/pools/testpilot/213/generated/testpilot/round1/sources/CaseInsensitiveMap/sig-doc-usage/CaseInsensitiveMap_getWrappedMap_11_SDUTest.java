package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_getWrappedMap_11_SDUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and add entries with different casings
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 1);
        ciMap.put("keyTwo", 2);

        // Retrieve the underlying wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map should contain exactly the same number of entries
        assertEquals("Wrapped map should have 2 entries", 2, wrapped.size());

        // All keys in the wrapped map must be instances of CaseInsensitiveString
        for (Object key : wrapped.keySet()) {
            assertTrue("Key should be a CaseInsensitiveString", key instanceof CaseInsensitiveString);
        }

        // Access values via the internal CaseInsensitiveString keys
        assertEquals(Integer.valueOf(1),
                wrapped.get(new CaseInsensitiveString("KEYONE")));
        assertEquals(Integer.valueOf(2),
                wrapped.get(new CaseInsensitiveString("KEYtwo")));

        // Modifying the wrapped map should be reflected in the outer map
        wrapped.put(new CaseInsensitiveString("KeYtHrEe"), 3);
        assertEquals(Integer.valueOf(3), ciMap.get("keythree"));
        assertEquals(3, ciMap.size());
    }
}
