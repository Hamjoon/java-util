package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_getWrappedMap_11_SUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", "value1");
        ciMap.put("KEYTWO", "value2");

        // Retrieve the underlying (wrapped) map
        Map<String, String> wrapped = ciMap.getWrappedMap();

        // Basic sanity checks
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should contain the same number of entries as the CI map",
                     ciMap.size(), wrapped.size());

        // Verify that the wrapped map holds the original keys (case preserved)
        assertTrue("Wrapped map should contain original key 'KeyOne'", wrapped.containsKey("KeyOne"));
        assertTrue("Wrapped map should contain original key 'KEYTWO'", wrapped.containsKey("KEYTWO"));
        assertEquals("value1", wrapped.get("KeyOne"));
        assertEquals("value2", wrapped.get("KEYTWO"));

        // Mutate the wrapped map and ensure the CI map reflects the change
        wrapped.put("ThReE", "value3");
        assertEquals("CI map should see the new entry via case‑insensitive lookup",
                     "value3", ciMap.get("three"));

        // Remove an entry via the wrapped map and verify removal in the CI map
        wrapped.remove("KeyOne");
        assertFalse("CI map should no longer contain 'keyone' after removal from wrapped map",
                    ciMap.containsKey("keyone"));
        assertEquals("CI map size should be reduced after removal", 2, ciMap.size());
    }
}
