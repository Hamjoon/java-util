package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code values()} view of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_values_22_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected Map<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testValues() {
        // Concrete implementation of the abstract class.
        TestMap<String, Integer> map = new TestMap<>();

        // Populate the map.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the values collection.
        Collection<Integer> values = map.values();

        // The collection should reflect the map's contents.
        assertEquals("Values collection size should match map size", 3, values.size());
        assertTrue("Values should contain 1", values.contains(1));
        assertTrue("Values should contain 2", values.contains(2));
        assertTrue("Values should contain 3", values.contains(3));

        // Verify that the iterator traverses all values.
        int sum = 0;
        for (Integer v : values) {
            sum += v;
        }
        assertEquals("Sum of values should be 6", 6, sum);

        // Removing an entry from the map must be reflected in the values view.
        map.remove("b");
        assertEquals("Values collection size should shrink after removal", 2, values.size());
        assertFalse("Values should no longer contain 2", values.contains(2));

        // The values view is unmodifiable – attempts to add should throw.
        try {
            values.add(4);
            fail("Adding to values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The map itself must reject null values (null‑safety contract).
        try {
            map.put("d", null);
            fail("Putting a null value should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
