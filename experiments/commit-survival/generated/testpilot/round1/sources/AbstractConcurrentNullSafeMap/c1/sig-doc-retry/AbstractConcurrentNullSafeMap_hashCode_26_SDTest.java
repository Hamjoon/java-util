package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The contract states that the hash code of the map is the sum of the hash codes of its entries.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SDTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public SimpleMap() {
            // The AbstractConcurrentNullSafeMap constructor expects a raw ConcurrentMap,
            // so we cast the generic ConcurrentHashMap accordingly.
            super((ConcurrentMap) new ConcurrentHashMap<K, V>());
        }
    }

    @Test
    public void testHashCode() {
        // Create two maps with identical content
        SimpleMap<String, Integer> map1 = new SimpleMap<>();
        SimpleMap<String, Integer> map2 = new SimpleMap<>();

        map1.put("one", 1);
        map1.put("two", 2);
        map1.put("three", 3);

        map2.put("one", 1);
        map2.put("two", 2);
        map2.put("three", 3);

        // Compute the expected hash code as the sum of the entry hash codes
        int expected = 0;
        for (Map.Entry<String, Integer> e : map1.entrySet()) {
            expected += e.hashCode();
        }

        // Verify that the map's hashCode matches the expected sum
        assertEquals("hashCode should be the sum of entry hash codes", expected, map1.hashCode());

        // Verify that two equal maps have the same hash code
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertEquals("Equal maps must have identical hash codes", map1.hashCode(), map2.hashCode());
    }
}
