package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code keySet()} view returned by {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that supplies a concrete {@link java.util.concurrent.ConcurrentMap} to the
     * protected constructor of the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            // The abstract class expects a ConcurrentMap<Object,Object> in its constructor.
            // A plain ConcurrentHashMap works fine; the generic types are erased at runtime.
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testKeySet() {
        // create a map and populate it with a null key and regular keys
        TestMap<String, Integer> map = new TestMap<>();
        map.put(null, 1);
        map.put("a", 2);
        map.put("b", 3);

        // obtain the key set view
        Set<String> keySet = map.keySet();

        // size must reflect the number of entries
        assertEquals(3, keySet.size());

        // the set must contain both the null key and the regular keys
        assertTrue(keySet.contains(null));
        assertTrue(keySet.contains("a"));
        assertTrue(keySet.contains("b"));
        assertFalse(keySet.contains("c"));

        // iterator must return all keys (order is not guaranteed)
        Iterator<String> it = keySet.iterator();
        int count = 0;
        boolean seenNull = false, seenA = false, seenB = false;
        while (it.hasNext()) {
            String k = it.next();
            count++;
            if (k == null) {
                seenNull = true;
            } else if ("a".equals(k)) {
                seenA = true;
            } else if ("b".equals(k)) {
                seenB = true;
            }
        }
        assertEquals(3, count);
        assertTrue(seenNull);
        assertTrue(seenA);
        assertTrue(seenB);

        // remove a key via the set view and verify the map is updated
        assertTrue(keySet.remove("a"));
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));
        assertFalse(keySet.contains("a"));

        // remove the null key via the set view
        assertTrue(keySet.remove(null));
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
        assertFalse(keySet.contains(null));

        // clear the set and verify the map becomes empty
        keySet.clear();
        assertTrue(map.isEmpty());
        assertTrue(keySet.isEmpty());
    }
}
