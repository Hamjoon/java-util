package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testEquals() {
        // two empty maps – should be equal
        TestMap<String, Integer> empty1 = new TestMap<>();
        TestMap<String, Integer> empty2 = new TestMap<>();
        assertTrue("Two empty maps must be equal", empty1.equals(empty2));
        assertTrue("Map must be equal to itself", empty1.equals(empty1));

        // map compared with null – must be false
        assertFalse("Map must not be equal to null", empty1.equals(null));

        // map compared with an unrelated type – must be false
        assertFalse("Map must not be equal to an object of another type", empty1.equals("some string"));

        // populate both maps with identical entries
        TestMap<String, Integer> mapA = new TestMap<>();
        TestMap<String, Integer> mapB = new TestMap<>();

        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("three", 3);

        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("three", 3);

        // they should be equal
        assertTrue("Maps with identical entries must be equal", mapA.equals(mapB));
        assertTrue("Equality must be symmetric", mapB.equals(mapA));

        // change a value in one map – equality must break
        mapB.put("two", 22);
        assertFalse("Maps with differing values must not be equal", mapA.equals(mapB));

        // restore equality and then remove a key – must not be equal
        mapB.put("two", 2);
        mapB.remove("three");
        assertFalse("Maps with differing key sets must not be equal", mapA.equals(mapB));
    }
}
