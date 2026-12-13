package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_STest {

    /**
     * Helper concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestConcurrentNullSafeMap() {
            super();
        }

        @Override
        protected Map<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testEquals() {
        // Create two concrete TestConcurrentNullSafeMap instances with identical content
        Map<Integer, String> map1 = new TestConcurrentNullSafeMap<>();
        Map<Integer, String> map2 = new TestConcurrentNullSafeMap<>();

        map1.put(1, "one");
        map1.put(2, "two");
        map2.put(1, "one");
        map2.put(2, "two");

        // Reflexive
        assertTrue(map1.equals(map1));

        // Symmetric with another map of the same concrete type
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // Equality with a different Map implementation having the same entries
        Map<Integer, String> hashMap = new HashMap<>();
        hashMap.put(1, "one");
        hashMap.put(2, "two");
        assertTrue(map1.equals(hashMap));
        assertTrue(hashMap.equals(map1));

        // Change an entry in map2 – now they should not be equal
        map2.put(2, "TWO");
        assertFalse(map1.equals(map2));
        assertFalse(map2.equals(map1));

        // Comparison with null must be false
        assertFalse(map1.equals(null));

        // Comparison with an object of a different type must be false
        assertFalse(map1.equals("not a map"));
    }
}
