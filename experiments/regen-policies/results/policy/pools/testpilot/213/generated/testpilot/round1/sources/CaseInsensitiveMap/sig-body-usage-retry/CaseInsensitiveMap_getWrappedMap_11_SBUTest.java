package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 *
 * The {@code getWrappedMap()} method returns a snapshot of the internal map.
 * Modifying the returned map must **not** affect the {@code CaseInsensitiveMap}
 * instance itself. This test verifies that contract.
 */
public class CaseInsensitiveMap_getWrappedMap_11_SBUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and add an entry via the public API
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", 100);

        // Retrieve the underlying map snapshot
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map should not be null and should contain the entry we added
        assertNotNull("Wrapped map should not be null", wrapped);
        assertEquals("Wrapped map should contain exactly one entry", 1, wrapped.size());
        assertTrue("Wrapped map should contain the value we put", wrapped.containsValue(100));

        // The underlying map instance should be the same on subsequent calls
        assertSame("Subsequent calls must return the same map instance",
                wrapped, ciMap.getWrappedMap());

        // Modify the wrapped map directly – this must NOT affect the CI map
        wrapped.put("KeyTwo", 200);

        // Verify the wrapped map reflects the change
        assertEquals("Wrapped map should now contain the new entry", Integer.valueOf(200),
                wrapped.get("KeyTwo"));
        assertEquals("Wrapped map size should now be 2", 2, wrapped.size());

        // Verify the CI map is unchanged
        assertNull("CI map should NOT reflect the new entry added via wrapped map", ciMap.get("KeyTwo"));
        assertEquals("CI map size should remain unchanged", 1, ciMap.size());

        // Verify case‑insensitivity works for the original entry
        assertEquals("Case‑insensitive lookup should succeed for original entry",
                Integer.valueOf(100), ciMap.get("keyone"));
    }
}
