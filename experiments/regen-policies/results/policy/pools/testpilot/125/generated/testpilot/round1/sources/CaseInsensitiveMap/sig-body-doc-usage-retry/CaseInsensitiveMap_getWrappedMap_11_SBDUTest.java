package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 *
 * The {@code getWrappedMap()} method returns the internal map that actually stores the
 * entries.  Because the internal map stores keys as {@code CaseInsensitiveString}
 * objects, modifications made directly to the wrapped map are visible through the
 * outer {@code CaseInsensitiveMap} only when the same key (or an equivalent
 * case‑insensitive key) is used.  This test reflects that behaviour.
 */
public class CaseInsensitiveMap_getWrappedMap_11_SBDUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("First", 10);
        ciMap.put("second", 20);

        // Retrieve the wrapped map
        Map<String, Integer> wrapped1 = ciMap.getWrappedMap();
        assertNotNull("Wrapped map should not be null", wrapped1);
        assertEquals("Wrapped map should contain the same number of entries as the outer map",
                     ciMap.size(), wrapped1.size());

        // The same instance should be returned on subsequent calls
        Map<String, Integer> wrapped2 = ciMap.getWrappedMap();
        assertSame("Subsequent calls must return the same wrapped map instance", wrapped1, wrapped2);

        // Modifying the wrapped map must be reflected in the outer map when the same key
        // (or an equivalent case‑insensitive key) is used.
        wrapped1.put("THIRD", 30);
        // The outer map sees the entry when queried with the exact key used in the wrapped map
        assertEquals("Outer map should see the entry added via the wrapped map (exact key)",
                     Integer.valueOf(30), ciMap.get("THIRD"));
        // It also works case‑insensitively because the outer map normalises the key
        assertEquals("Outer map should also see the entry case‑insensitively",
                     Integer.valueOf(30), ciMap.get("third"));

        // Conversely, adding via the outer map must be visible in the wrapped map.
        ciMap.put("FoUrTh", 40);
        // The wrapped map stores a case‑insensitive key, so a direct lookup with the same
        // literal string works (the internal key's equals() is case‑insensitive).
        assertEquals("Wrapped map should contain the entry added via the outer map",
                     Integer.valueOf(40), wrapped1.get("FoUrTh"));
        // And a different case also works.
        assertEquals("Wrapped map should also retrieve the value case‑insensitively",
                     Integer.valueOf(40), wrapped1.get("fourth"));
    }
}
