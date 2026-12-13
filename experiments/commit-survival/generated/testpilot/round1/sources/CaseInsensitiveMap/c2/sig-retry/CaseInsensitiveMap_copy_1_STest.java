package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code copy(Map<K,V>, Map<K,V>)} method of {@link CaseInsensitiveMap}.
 * The test class resides in the same package, therefore the protected method is directly accessible.
 *
 * The {@code copy} implementation copies all entries from the source map into the destination map,
 * overwriting existing keys that match (case‑insensitively) but **does not** remove keys that are
 * present only in the destination map. The test has been updated to reflect this behaviour.
 */
public class CaseInsensitiveMap_copy_1_STest {

    @Test
    public void testCopy() {
        // Arrange – source map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        source.put("KeyOne", 1);
        source.put("KEYTWO", 2);
        source.put("kEyThReE", 3);

        // Destination map already contains a key that will be overwritten
        // and another key that is not present in the source map.
        CaseInsensitiveMap<String, Integer> dest = new CaseInsensitiveMap<>();
        dest.put("keyone", 99);   // will be replaced by 1
        dest.put("oldKey", 42);   // will remain because copy does not clear the map

        // Act – invoke the protected copy method via an instance of the class
        CaseInsensitiveMap<String, Integer> mapInstance = new CaseInsensitiveMap<>();
        Map<String, Integer> returned = mapInstance.copy(source, dest);

        // Assert – the returned map should be the same instance as the destination map
        assertSame("copy should return the destination map", dest, returned);

        // The destination map must now contain the three entries from the source map
        // plus the original entry that was not overwritten.
        assertEquals("Destination map should contain source entries plus untouched entries",
                     source.size() + 1, dest.size());

        // Verify each entry from the source map is present and case‑insensitive look‑ups work
        assertEquals(Integer.valueOf(1), dest.get("keyone"));
        assertEquals(Integer.valueOf(2), dest.get("keytwo"));
        assertEquals(Integer.valueOf(3), dest.get("KEYTHREE"));

        // Ensure the old entry that was not in the source is still present
        assertTrue("Old entry should still be present", dest.containsKey("oldKey"));
        assertEquals(Integer.valueOf(42), dest.get("oldKey"));
    }
}
