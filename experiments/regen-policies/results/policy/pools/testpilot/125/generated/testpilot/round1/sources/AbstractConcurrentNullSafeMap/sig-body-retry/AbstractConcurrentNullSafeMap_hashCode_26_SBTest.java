package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractMap;
import java.util.Map;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that can be instantiated for testing purposes.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        // No additional behaviour required – the abstract class already provides
        // concrete implementations for all map operations using its internal map.
    }

    @Test
    public void testHashCode() {
        // Use a real instance (not a mock) so the internal map is properly initialised.
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap();

        // Populate the map with a mixture of normal, null‑key and null‑value entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 3);          // null key
        map.put("four", null);     // null value
        map.put(null, null);       // both null

        // Compute the expected hash code according to the implementation:
        // h += (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode())
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            int keyHash = (e.getKey() == null) ? 0 : e.getKey().hashCode();
            int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
            expected += keyHash ^ valueHash;
        }

        // Verify that the real hashCode() method produces the same result.
        assertEquals("hashCode() should sum keyHash ^ valueHash for all entries",
                     expected, map.hashCode());
    }
}
