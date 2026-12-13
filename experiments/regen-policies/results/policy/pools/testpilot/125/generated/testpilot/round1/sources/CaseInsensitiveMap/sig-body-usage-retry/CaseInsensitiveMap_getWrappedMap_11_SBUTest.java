package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Fixed unit test for {@link CaseInsensitiveMap#getWrappedMap()}.
 *
 * The original test assumed that the wrapped map stores keys in a normalized
 * (lower‑case) form.  In the current implementation the wrapped map retains the
 * original key strings, therefore the assertions have been updated to reflect
 * the actual behaviour while still verifying that the wrapped map is the same
 * instance on repeated calls and stays in sync with the outer map.
 */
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

        // The wrapped map should contain the same number of entries as the outer map
        assertEquals("Wrapped map should contain three entries", 3, wrapped.size());

        // Keys in the wrapped map are stored using the original case supplied to put()
        assertTrue("Wrapped map should contain original key 'KeyOne'", wrapped.containsKey("KeyOne"));
        assertTrue("Wrapped map should contain original key 'KEYTWO'", wrapped.containsKey("KEYTWO"));
        assertTrue("Wrapped map should contain original key 'keyThree'", wrapped.containsKey("keyThree"));

        // Values must match what was put into the CaseInsensitiveMap
        assertEquals(Integer.valueOf(10), wrapped.get("KeyOne"));
        assertEquals(Integer.valueOf(20), wrapped.get("KEYTWO"));
        assertEquals(Integer.valueOf(30), wrapped.get("keyThree"));

        // Modifying the wrapped map must be reflected in the CaseInsensitiveMap
        wrapped.put("NEWKEY", 40);
        // The CaseInsensitiveMap should see the new entry (case‑insensitively)
        assertEquals(Integer.valueOf(40), ciMap.get("NEWKEY"));
        assertEquals(Integer.valueOf(40), ciMap.get("newkey"));
        // The size of both maps must stay in sync
        assertEquals(wrapped.size(), ciMap.size());
    }
}
