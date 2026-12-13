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

        // Verify that the wrapped map contains the *normalized* keys that were inserted.
        // CaseInsensitiveMap stores keys in lower‑case form internally.
        assertTrue("Wrapped map should contain the normalized key 'keyone'",
                   wrapped.containsKey("keyone"));
        assertTrue("Wrapped map should contain the normalized key 'keytwo'",
                   wrapped.containsKey("keytwo"));

        // Verify that the wrapped map is the same instance on subsequent calls
        Map<String, String> wrappedAgain = ciMap.getWrappedMap();
        assertSame("Subsequent calls to getWrappedMap() should return the same instance",
                   wrapped, wrappedAgain);

        // Mutate the wrapped map directly and ensure the CI map reflects the change
        wrapped.put("KEYTHREE", "value3"); // will be stored as "keythree"
        assertEquals("CI map should see the entry added via the wrapped map (case‑insensitive lookup)",
                     "value3", ciMap.get("keythree"));

        // Remove an entry via the wrapped map and verify the CI map updates accordingly
        // Use the normalized key because the underlying map stores lower‑case keys.
        wrapped.remove("KeyOne".toLowerCase());
        assertNull("CI map should no longer contain 'KeyOne' after removal from wrapped map",
                   ciMap.get("keyone"));
        assertEquals("CI map size should reflect removal", 2, ciMap.size());
    }
}
