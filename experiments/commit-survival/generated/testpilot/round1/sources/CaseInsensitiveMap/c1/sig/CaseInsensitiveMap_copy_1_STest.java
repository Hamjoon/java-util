package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code copy(Map<K,V>,Map<K,V>)} method of {@link CaseInsensitiveMap}.
 * The method is exercised via a concrete subclass that makes the method public.
 */
public class CaseInsensitiveMap_copy_1_STest {

    /** Simple concrete subclass that exposes the protected copy method. */
    private static class ExposedCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> copyPublic(Map<K, V> source, Map<K, V> dest) {
            return super.copy(source, dest);
        }
    }

    @Test
    public void testCopy() {
        // ----- arrange -------------------------------------------------------
        // source map with mixed‑case keys
        Map<String, Integer> source = new HashMap<>();
        source.put("FirstKey", 1);
        source.put("secondkey", 2);
        source.put("THIRDKEY", 3);

        // destination map is a CaseInsensitiveMap (empty initially)
        ExposedCaseInsensitiveMap<String, Integer> dest = new ExposedCaseInsensitiveMap<>();

        // ----- act -----------------------------------------------------------
        Map<String, Integer> returned = dest.copyPublic(source, dest);

        // ----- assert ---------------------------------------------------------
        // The method should return the destination map instance
        assertSame("copy should return the destination map", dest, returned);

        // All entries must be present
        assertEquals("Destination map should contain the same number of entries as source",
                source.size(), dest.size());

        // Keys must be accessible case‑insensitively
        assertEquals(Integer.valueOf(1), dest.get("firstkey"));
        assertEquals(Integer.valueOf(2), dest.get("SECONDKEY"));
        assertEquals(Integer.valueOf(3), dest.get("thirdkey"));

        // Original source map must remain unchanged
        assertEquals(Integer.valueOf(1), source.get("FirstKey"));
        assertEquals(Integer.valueOf(2), source.get("secondkey"));
        assertEquals(Integer.valueOf(3), source.get("THIRDKEY"));
    }
}
