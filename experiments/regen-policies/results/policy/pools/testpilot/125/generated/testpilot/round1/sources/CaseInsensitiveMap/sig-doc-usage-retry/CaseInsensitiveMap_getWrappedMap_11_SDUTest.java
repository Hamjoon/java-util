package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class CaseInsensitiveMap_getWrappedMap_11_SDUTest {

    @Test
    public void testGetWrappedMap() {
        // Create a CaseInsensitiveMap and add entries that differ only by case
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Foo", 10);
        ciMap.put("foo", 20); // should replace the previous entry

        // Retrieve the underlying wrapped map
        Map<String, Integer> wrapped = ciMap.getWrappedMap();

        // The wrapped map must reflect the case‑insensitive behaviour
        assertEquals("Wrapped map should have exactly one entry", 1, wrapped.size());

        // The key stored in the wrapped map should be the internal case‑insensitive key type
        Iterator<String> it = wrapped.keySet().iterator();
        assertTrue("Wrapped map should contain a key", it.hasNext());
        Object key = it.next();

        // Verify that the key's runtime class name matches the expected internal class
        // (we avoid a direct import of CaseInsensitiveString to keep the test compile‑time safe)
        assertEquals("Key in wrapped map should be a CaseInsensitiveString implementation",
                     "CaseInsensitiveString", key.getClass().getSimpleName());

        // The value must be the one from the last put (20)
        assertEquals(Integer.valueOf(20), wrapped.get("FOO"));

        // Modifying the wrapped map directly must be visible through the CaseInsensitiveMap
        @SuppressWarnings("unchecked")
        Map rawWrapped = (Map) wrapped; // use raw type to insert a raw key
        rawWrapped.put("Bar", 30);
        assertEquals("Modification via wrapped map must be reflected in ciMap",
                     Integer.valueOf(30), ciMap.get("bAr"));

        // Conversely, changes via the CaseInsensitiveMap must appear in the wrapped map
        ciMap.put("baz", 40);
        assertEquals("Change via ciMap must be visible in wrapped map",
                     Integer.valueOf(40), wrapped.get("BAZ"));
    }
}
