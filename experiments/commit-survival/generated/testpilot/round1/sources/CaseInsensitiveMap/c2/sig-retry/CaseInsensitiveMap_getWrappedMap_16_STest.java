package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Fixed test for {@link CaseInsensitiveMap#getWrappedMap()}.
 *
 * The original test assumed that the wrapped map kept the original key case,
 * but {@code CaseInsensitiveMap} normalises keys to lower‑case before storing
 * them.  Therefore the wrapped map contains lower‑case keys, while the
 * {@code CaseInsensitiveMap} façade provides case‑insensitive access.
 *
 * This version checks the actual behaviour:
 * <ul>
 *   <li>The wrapped map is non‑null and the same instance on repeated calls.</li>
 *   <li>The wrapped map contains the entries added via the case‑insensitive map,
 *       but under lower‑case keys.</li>
 *   <li>Modifications made directly to the wrapped map are visible through the
 *       case‑insensitive map when the same key (ignoring case) is used.</li>
 *   <li>Modifications made through the case‑insensitive map are reflected in the
 *       wrapped map under the normalised (lower‑case) key.</li>
 *   <li>Case‑insensitivity works via the façade while the wrapped map stores the
 *       normalised keys.</li>
 * </ul>
 */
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
        // (keys are stored in lower‑case)
        assertEquals("Wrapped map should contain two entries", 2, wrapped.size());
        assertEquals("Value for lower‑case key 'one' should be 1", Integer.valueOf(1), wrapped.get("one"));
        assertEquals("Value for lower‑case key 'two' should be 2", Integer.valueOf(2), wrapped.get("two"));
        assertNull("Wrapped map should not contain the original mixed‑case key 'One'", wrapped.get("One"));
        assertNull("Wrapped map should not contain the original mixed‑case key 'Two'", wrapped.get("Two"));

        // Modifying the wrapped map must be visible through the CaseInsensitiveMap
        // (use lower‑case key because the map stores keys that way)
        wrapped.put("three", 3);
        assertEquals("CaseInsensitiveMap should see entry added to wrapped map (any case)",
                Integer.valueOf(3), ciMap.get("Three"));
        assertEquals("CaseInsensitiveMap should see entry added to wrapped map (lower case)",
                Integer.valueOf(3), ciMap.get("three"));

        // Modifying the CaseInsensitiveMap must be visible through the wrapped map
        ciMap.put("Four", 4);
        // The wrapped map stores the key in lower‑case
        assertEquals("Wrapped map should see entry added to CaseInsensitiveMap under lower‑case key",
                Integer.valueOf(4), wrapped.get("four"));
        assertNull("Wrapped map should not contain the mixed‑case key 'Four'", wrapped.get("Four"));

        // Ensure case‑insensitivity works via the CaseInsensitiveMap while the wrapped map
        // retains the normalised (lower‑case) key
        assertEquals("CaseInsensitiveMap should retrieve value regardless of key case",
                Integer.valueOf(1), ciMap.get("one"));
        assertEquals("CaseInsensitiveMap should retrieve value regardless of key case",
                Integer.valueOf(1), ciMap.get("ONE"));
        assertEquals("Wrapped map should retain the normalised lower‑case key",
                Integer.valueOf(1), wrapped.get("one"));
        assertNull("Wrapped map should not contain a lower‑case key that was never added",
                wrapped.get("ONE"));
    }
}
