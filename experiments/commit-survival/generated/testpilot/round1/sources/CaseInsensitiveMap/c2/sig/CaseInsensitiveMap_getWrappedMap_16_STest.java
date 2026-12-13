package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_getWrappedMap_16_STest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", 1);
        ciMap.put("Two", 2);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null and must be the same instance on repeated calls
        assertNotNull("Wrapped map should not be null", wrapped);
        assertSame("Repeated calls to getWrappedMap should return the same instance",
                wrapped, ciMap.getWrappedMap());

        // Verify that the wrapped map reflects the entries added via the CaseInsensitiveMap
        assertEquals("Wrapped map should contain two entries", 2, wrapped.size());
        assertEquals("Value for key 'One' should be 1", Integer.valueOf(1), wrapped.get("One"));
        assertEquals("Value for key 'Two' should be 2", Integer.valueOf(2), wrapped.get("Two"));

        // Modifying the wrapped map must be visible through the CaseInsensitiveMap
        wrapped.put("Three", 3);
        assertEquals("CaseInsensitiveMap should see entry added to wrapped map",
                Integer.valueOf(3), ciMap.get("Three"));

        // Modifying the CaseInsensitiveMap must be visible through the wrapped map
        ciMap.put("Four", 4);
        assertEquals("Wrapped map should see entry added to CaseInsensitiveMap",
                Integer.valueOf(4), wrapped.get("Four"));

        // Ensure case‑insensitivity works via the CaseInsensitiveMap while the wrapped map
        // retains the original key case
        assertEquals("CaseInsensitiveMap should retrieve value regardless of key case",
                Integer.valueOf(1), ciMap.get("one"));
        assertEquals("Wrapped map should retain the original key case",
                Integer.valueOf(1), wrapped.get("One"));
        assertNull("Wrapped map should not contain a lower‑case key", wrapped.get("one"));
    }
}
