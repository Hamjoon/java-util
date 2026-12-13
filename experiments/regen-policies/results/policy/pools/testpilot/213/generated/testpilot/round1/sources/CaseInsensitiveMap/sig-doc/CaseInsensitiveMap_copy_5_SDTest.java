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
        assertEquals("Destination map should contain the same number of entries as source", source.size(), dest.size());

        // Verify case‑insensitive lookup works for each key
        assertEquals("value1", dest.get("keyone"));
        assertEquals("value1", dest.get("KEYONE"));
        assertEquals("value2", dest.get("keytwo"));
        assertEquals("value2", dest.get("KeyTwo"));
        assertEquals("value3", dest.get("KEYTHREE"));
        assertEquals("value3", dest.get("keYtHrEe"));

        // Also verify that the original key objects are not stored (they are wrapped/normalized)
        // The internal map should not contain the exact mixed‑case keys; we check via entrySet
        for (Map.Entry<String, String> entry : dest.entrySet()) {
            assertTrue("Stored key should be lower‑cased", entry.getKey().equals(entry.getKey().toLowerCase()));
        }
    }
}
