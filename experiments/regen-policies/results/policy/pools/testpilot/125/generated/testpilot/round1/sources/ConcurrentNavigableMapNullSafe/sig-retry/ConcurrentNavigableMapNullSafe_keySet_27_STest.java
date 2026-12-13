package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#keySet()}.
 */
public class ConcurrentNavigableMapNullSafe_keySet_27_STest {

    @Test
    public void testKeySet() {
        // -----------------------------------------------------------------
        // 1. Normal map – verify that the returned set reflects the map
        // -----------------------------------------------------------------
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "a");
        backingMap.put(2, "b");
        backingMap.put(3, "c");

        // Explicit generic type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);
        NavigableSet<Integer> keySet = safeMap.keySet();

        // the set must never be null
        assertNotNull("keySet() returned null", keySet);
        // it must contain exactly the keys that were put into the backing map
        assertEquals("Unexpected keySet size", 3, keySet.size());
        assertThat("Keys are not as expected", keySet, Matchers.contains(1, 2, 3));

        // removing a key via the view must affect the underlying map
        assertTrue("Failed to remove key via keySet", keySet.remove(2));
        assertFalse("Backing map still contains removed key", backingMap.containsKey(2));
        assertEquals("keySet size after removal is wrong", 2, keySet.size());

        // adding a key directly to the backing map must be reflected in the view
        backingMap.put(4, "d");
        assertTrue("keySet does not reflect newly added key", keySet.contains(4));
        assertEquals("keySet size after external addition is wrong", 3, keySet.size());

        // the set view must be unmodifiable for addition (as per Map.keySet contract)
        try {
            keySet.add(5);
            fail("keySet.add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // -----------------------------------------------------------------
        // 2. Null backing map – verify that the wrapper returns an empty set
        // -----------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> nullSafeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        NavigableSet<Integer> emptyKeySet = nullSafeMap.keySet();

        assertNotNull("keySet() on null‑backed map returned null", emptyKeySet);
        assertTrue("keySet() on null‑backed map should be empty", emptyKeySet.isEmpty());

        // operations on the empty set must behave like a normal empty NavigableSet
        assertFalse("remove on empty keySet should return false", emptyKeySet.remove(1));
        try {
            emptyKeySet.add(1);
            fail("add on empty keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
