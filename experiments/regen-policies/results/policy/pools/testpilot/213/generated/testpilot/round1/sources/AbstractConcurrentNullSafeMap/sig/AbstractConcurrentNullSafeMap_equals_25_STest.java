package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_STest {

    /**
     * Simple concrete implementation of AbstractConcurrentNullSafeMap that delegates
     * all operations to an internal {@link ConcurrentHashMap}.  This is sufficient for
     * exercising the {@code equals(Object)} implementation.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testEquals() {
        // two AbstractConcurrentNullSafeMap instances with identical contents
        TestMap<String, Integer> map1 = new TestMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        TestMap<String, Integer> map2 = new TestMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        // reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // symmetric with another AbstractConcurrentNullSafeMap
        assertTrue("Maps with same entries should be equal (1)", map1.equals(map2));
        assertTrue("Maps with same entries should be equal (2)", map2.equals(map1));

        // comparison with a standard HashMap (Map contract)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("AbstractConcurrentNullSafeMap should equal a regular Map with same entries", map1.equals(hashMap));
        assertTrue("Regular Map should equal AbstractConcurrentNullSafeMap with same entries", hashMap.equals(map1));

        // inequality with null
        assertFalse("Map should not be equal to null", map1.equals(null));

        // inequality with an object of a different type
        assertFalse("Map should not be equal to an unrelated object", map1.equals("some string"));

        // inequality when contents differ
        TestMap<String, Integer> map3 = new TestMap<>();
        map3.put("a", 1);
        map3.put("b", 99); // different value
        assertFalse("Maps with different entries should not be equal", map1.equals(map3));
    }
}
