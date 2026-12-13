package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code copy(Map<K,V>,Map<K,V>)} method of {@link CaseInsensitiveMap}.
 * The test uses a concrete subclass that exposes the method as {@code copyPublic} so it can be
 * invoked from the test code.
 */
public class CaseInsensitiveMap_copy_5_SDTest {

    /**
     * Verifies that {@code copy} copies all entries from the source map to the destination map
     * and that string keys are wrapped so that the destination map behaves case‑insensitively.
     */
    @Test
    public void testCopy() {
        // source map with mixed‑case keys
        Map<String, Integer> source = new HashMap<>();
        source.put("FirstKey", 10);
        source.put("secondKEY", 20);
        source.put("THIRDkey", 30);

        // destination map – a fresh CaseInsensitiveMap
        CaseInsensitiveMap<String, Integer> dest = new CaseInsensitiveMap<>();

        // Subclass exposing the protected copy method
        CaseInsensitiveMap<String, Integer> exposer = new CaseInsensitiveMap<String, Integer>() {
            @Override
            public Map<String, Integer> copy(Map<String, Integer> src, Map<String, Integer> dst) {
                // call the original protected implementation
                return super.copy(src, dst);
            }
        };

        // Perform the copy
        Map<String, Integer> result = exposer.copy(source, dest);

        // The returned map should be the same instance as the destination map
        assertSame("copy should return the destination map", dest, result);

        // All entries must be present
        assertEquals("Destination map should contain three entries", 3, dest.size());

        // Verify case‑insensitive access
        assertEquals(Integer.valueOf(10), dest.get("firstkey"));
        assertEquals(Integer.valueOf(10), dest.get("FIRSTKEY"));
        assertEquals(Integer.valueOf(20), dest.get("SecondKey"));
        assertEquals(Integer.valueOf(20), dest.get("secondkey"));
        assertEquals(Integer.valueOf(30), dest.get("thirdKEY"));
        assertEquals(Integer.valueOf(30), dest.get("THIRDKEY"));

        // Ensure the original source map is unchanged
        assertEquals(Integer.valueOf(10), source.get("FirstKey"));
        assertEquals(Integer.valueOf(20), source.get("secondKEY"));
        assertEquals(Integer.valueOf(30), source.get("THIRDkey"));
    }
}
