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
public class CaseInsensitiveMap_determineBackingMap_4_SBDTest {

    /**
     * Subclass that exposes the protected {@code determineBackingMap} method for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> callDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMap() {
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();

        // 1. Verify that an IdentityHashMap source triggers IllegalArgumentException
        IdentityHashMap<String, String> identitySource = new IdentityHashMap<>();
        identitySource.put("Key", "Value");
        try {
            map.callDetermineBackingMap(identitySource);
            fail("Expected IllegalArgumentException when source is an IdentityHashMap");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("IdentityHashMap"));
        }

        // 2. Verify that a regular HashMap source results in a LinkedHashMap copy
        HashMap<String, String> hashSource = new HashMap<>();
        hashSource.put("Alpha", "A");
        hashSource.put("Beta", "B");

        Map<String, String> result = map.callDetermineBackingMap(hashSource);

        // The result should be a new map (not the same instance)
        assertNotSame("Resulting map should be a new instance", hashSource, result);
        // The result should be a LinkedHashMap (default fallback)
        assertTrue("Resulting map should be a LinkedHashMap", result instanceof LinkedHashMap);
        // All entries must be copied correctly
        assertEquals("Result map size should match source", hashSource.size(), result.size());
        assertEquals("Alpha entry should be copied", "A", result.get("Alpha"));
        assertEquals("Beta entry should be copied", "B", result.get("Beta"));
    }
}
