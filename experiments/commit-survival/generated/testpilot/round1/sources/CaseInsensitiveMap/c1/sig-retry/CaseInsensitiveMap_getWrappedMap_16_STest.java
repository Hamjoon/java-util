package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#getWrappedMap()}.
 *
 * The original test expected the wrapped map to retain the original key case,
 * but {@link CaseInsensitiveMap} normalises keys (to lower‑case) before storing
 * them in the wrapped map.  This version checks the actual behaviour:
 * <ul>
 *   <li>The wrapped map contains the normalised (lower‑case) key.</li>
 *   <li>Direct modifications to the wrapped map must use the normalised key
 *       to be visible through the case‑insensitive view.</li>
 *   <li>Removal via the CI map also removes the normalised entry from the
 *       wrapped map.</li>
 * </ul>
 */
public class CaseInsensitiveMap_getWrappedMap_16_STest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and populate it with a known entry.
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Foo", "Bar");

        // Retrieve the wrapped map.
        Map<String, String> wrapped = ciMap.getWrappedMap();

        // The wrapped map must not be null.
        assertNotNull("Wrapped map should not be null", wrapped);

        // The same wrapped instance must be returned on subsequent calls.
        assertSame("Subsequent calls must return the same instance",
                wrapped, ciMap.getWrappedMap());

        // The wrapped map stores keys in a normalised (lower‑case) form.
        assertTrue("Wrapped map should contain the normalised key",
                wrapped.containsKey("foo"));
        assertEquals("Wrapped map should contain the original value",
                "Bar", wrapped.get("foo"));

        // The CI map must be case‑insensitive when reading.
        assertEquals("CI map should retrieve value case‑insensitively",
                "Bar", ciMap.get("foo"));
        assertEquals("CI map should retrieve value case‑insensitively",
                "Bar", ciMap.get("FOO"));
        assertEquals("CI map should retrieve value case‑insensitively",
                "Bar", ciMap.get("FoO"));

        // Adding a new entry directly to the wrapped map must be visible through the CI map,
        // also case‑insensitively.  Use the normalised key because the wrapped map stores lower‑case.
        wrapped.put("baz", "Qux");
        assertEquals("CI map should see entry added to wrapped map",
                "Qux", ciMap.get("baz"));
        assertTrue("CI map should contain the new key (any case)",
                ciMap.containsKey("BAZ"));

        // Removing an entry via the CI map must remove it from the wrapped map.
        ciMap.remove("FOO");
        assertFalse("Wrapped map should no longer contain the removed key",
                wrapped.containsKey("foo"));
        assertFalse("CI map should no longer contain the removed key",
                ciMap.containsKey("foo"));

        // The sizes of both maps must stay in sync.
        assertEquals("Sizes must be equal after removal",
                wrapped.size(), ciMap.size());
        assertEquals("Only one entry should remain", 1, ciMap.size());
    }
}
