package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for the protected {@code determineBackingMap} method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_determineBackingMap_4_SBTest {

    /**
     * Subclass that exposes the protected {@code determineBackingMap} method for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> exposeDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMap() {
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();

        // 1. Verify that an IdentityHashMap causes an IllegalArgumentException
        IdentityHashMap<String, String> identityMap = new IdentityHashMap<>();
        identityMap.put("Key", "Value");
        try {
            map.exposeDetermineBackingMap(identityMap);
            fail("Expected IllegalArgumentException when source is an IdentityHashMap");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot create a CaseInsensitiveMap from an IdentityHashMap"));
        }

        // 2. Verify that a regular HashMap results in a copy with identical entries.
        //    The concrete type of the backing map is implementation‑dependent (HashMap or LinkedHashMap),
        //    so we only assert that it is a mutable Map implementation, not the original instance.
        HashMap<String, String> source = new HashMap<>();
        source.put("One", "1");
        source.put("Two", "2");
        source.put("Three", "3");

        Map<String, String> backing = map.exposeDetermineBackingMap(source);

        // The backing map should be a mutable Map implementation (HashMap or LinkedHashMap)
        assertTrue("Backing map should be a HashMap or LinkedHashMap",
                backing instanceof HashMap || backing instanceof LinkedHashMap);

        // It should contain the same entries as the source map
        assertEquals("Backing map size should match source size", source.size(), backing.size());
        for (Map.Entry<String, String> e : source.entrySet()) {
            assertTrue("Backing map should contain key: " + e.getKey(), backing.containsKey(e.getKey()));
            assertEquals("Value for key '" + e.getKey() + "' should match", e.getValue(), backing.get(e.getKey()));
        }

        // The backing map must be a different instance from the source map (i.e., a copy)
        assertNotSame("Backing map should be a different instance from source", source, backing);
    }
}
