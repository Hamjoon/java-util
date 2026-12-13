package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected copy(Map<K,V>,Map<K,V>) method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_copy_5_SBDTest {

    /**
     * Subclass that exposes the protected copy method for testing.
     */
    private static class TestableMap<K, V> extends CaseInsensitiveMap<K, V> {
        @SuppressWarnings("unchecked")
        public Map<K, V> copyPublic(Map<K, V> source, Map<K, V> dest) {
            return super.copy(source, dest);
        }
    }

    @Test
    public void testCopy() {
        // -----------------------------------------------------------------
        // 1. Copy from a regular HashMap (String keys) into a plain HashMap.
        //    The copy method should wrap the String keys in CIString objects.
        // -----------------------------------------------------------------
        Map<String, Integer> regularSource = new HashMap<>();
        regularSource.put("Alpha", 10);
        regularSource.put("BETA", 20);

        Map<String, Integer> regularDest = new HashMap<>();
        new TestableMap<String, Integer>().copyPublic(regularSource, regularDest);

        // The destination map must contain the same number of entries.
        assertEquals(2, regularDest.size());

        // Keys are stored as CIString, but case‑insensitive look‑ups must work.
        assertTrue(regularDest.containsKey("alpha"));
        assertTrue(regularDest.containsKey("beta"));
        assertEquals(Integer.valueOf(10), regularDest.get("ALPHA"));
        assertEquals(Integer.valueOf(20), regularDest.get("beta"));

        // Verify that the actual key objects are not plain Strings.
        Object firstKey = regularDest.keySet().iterator().next();
        assertFalse(firstKey instanceof String && !(firstKey instanceof CaseInsensitiveMap.CIString));
        assertTrue(firstKey instanceof CaseInsensitiveMap.CIString);

        // -----------------------------------------------------------------
        // 2. Copy from a CaseInsensitiveMap (which uses CaseInsensitiveEntry)
        //    into a plain HashMap. The original key objects should be preserved.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> ciSource = new CaseInsensitiveMap<>();
        ciSource.put("MixedCase", 30);
        ciSource.put("AnotherKey", 40);

        Map<String, Integer> ciDest = new HashMap<>();
        new TestableMap<String, Integer>().copyPublic(ciSource, ciDest);

        // Destination must contain the same entries.
        assertEquals(2, ciDest.size());
        assertTrue(ciDest.containsKey("MixedCase"));
        assertTrue(ciDest.containsKey("AnotherKey"));
        assertEquals(Integer.valueOf(30), ciDest.get("mixedcase"));
        assertEquals(Integer.valueOf(40), ciDest.get("anotherkey"));

        // The keys stored in the destination map should be the original String
        // instances, not CIString wrappers.
        for (Object key : ciDest.keySet()) {
            assertTrue(key instanceof String);
            assertFalse(key instanceof CaseInsensitiveMap.CIString);
        }
    }
}
