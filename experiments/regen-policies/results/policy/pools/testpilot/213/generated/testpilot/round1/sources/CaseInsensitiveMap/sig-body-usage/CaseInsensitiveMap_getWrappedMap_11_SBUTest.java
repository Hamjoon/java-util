package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 */
public class CaseInsensitiveMap_getWrappedMap_11_SBUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and add an entry via the public API
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 100);

        // Retrieve the underlying map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map should not be null and should contain the entry we added
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should contain exactly one entry", 1, wrapped.size());
        assertTrue("Wrapped map should contain the value we put", wrapped.containsValue(100));

        // The underlying map instance should be the same on subsequent calls
        assertSame("Subsequent calls must return the same map instance",
                wrapped, ciMap.getWrappedMap());

        // Modify the wrapped map directly and verify the changes are reflected in the CI map
        wrapped.put("KeyTwo", 200);
        assertEquals("CI map should reflect the new entry added via wrapped map", Integer.valueOf(200),
                ciMap.get("KeyTwo"));
        assertEquals("CI map size should now be 2", 2, ciMap.size());

        // Verify case‑insensitivity works for the entry added through the wrapped map
        assertEquals("Case‑insensitive lookup should succeed", Integer.valueOf(200),
                ciMap.get("keytwo"));
    }
}
