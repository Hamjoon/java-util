package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected copy(Map<K,V>, Map<K,V>) method of {@link CaseInsensitiveMap}.
 * The test lives in the same package, so the protected method is directly accessible.
 */
public class CaseInsensitiveMap_copy_5_SDTest {

    @Test
    public void testCopy() {
        // Prepare a source map with mixed‑case String keys
        Map<String, String> source = new HashMap<>();
        source.put("KeyOne", "value1");
        source.put("KEYTWO", "value2");
        source.put("kEyThReE", "value3");

        // Destination map is a CaseInsensitiveMap (empty initially)
        CaseInsensitiveMap<String, String> dest = new CaseInsensitiveMap<>();

        // Invoke the protected copy method (accessible because we are in the same package)
        Map<String, String> returned = dest.copy(source, dest);

        // The method should return the destination map itself
        assertSame("copy should return the destination map", dest, returned);

        // All entries must be copied
        assertEquals("Destination map should contain the same number of entries as source",
                     source.size(), dest.size());

        // Verify case‑insensitive lookup works for each key
        assertEquals("value1", dest.get("keyone"));
        assertEquals("value1", dest.get("KEYONE"));
        assertEquals("value2", dest.get("keytwo"));
        assertEquals("value2", dest.get("KeyTwo"));
        assertEquals("value3", dest.get("KEYTHREE"));
        assertEquals("value3", dest.get("keYtHrEe"));

        // Verify that the map treats keys case‑insensitively, regardless of how they are stored internally.
        // For each original key, the map must recognise both its lower‑case and upper‑case forms.
        for (String originalKey : source.keySet()) {
            assertTrue("Map should contain lower‑cased version of key: " + originalKey,
                       dest.containsKey(originalKey.toLowerCase()));
            assertTrue("Map should contain upper‑cased version of key: " + originalKey,
                       dest.containsKey(originalKey.toUpperCase()));
        }
    }
}
