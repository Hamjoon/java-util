package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_getWrappedMap_11_SUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it with a few entries
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", "value1");
        ciMap.put("keyTwo", "value2");

        // Retrieve the wrapped map
        Map<String, String> wrapped = ciMap.getWrappedMap();

        // Basic sanity checks
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should contain the same number of entries as the CI map",
                     ciMap.size(), wrapped.size());

        // Verify that the wrapped map contains the exact keys that were inserted
        assertTrue("Wrapped map should contain the original key 'KeyOne'", wrapped.containsKey("KeyOne"));
        assertTrue("Wrapped map should contain the original key 'keyTwo'", wrapped.containsKey("keyTwo"));

        // Verify that the wrapped map is the same instance on subsequent calls
        Map<String, String> wrappedAgain = ciMap.getWrappedMap();
        assertSame("Subsequent calls to getWrappedMap() should return the same instance",
                   wrapped, wrappedAgain);

        // Mutate the wrapped map directly and ensure the CI map reflects the change
        wrapped.put("KEYTHREE", "value3");
        assertEquals("CI map should see the entry added via the wrapped map (case‑insensitive lookup)",
                     "value3", ciMap.get("keythree"));

        // Remove an entry via the wrapped map and verify the CI map updates accordingly
        wrapped.remove("KeyOne");
        assertNull("CI map should no longer contain 'KeyOne' after removal from wrapped map",
                   ciMap.get("keyone"));
        assertEquals("CI map size should reflect removal", 2, ciMap.size());
    }
}
