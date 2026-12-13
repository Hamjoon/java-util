package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SBTest {

    @Test
    public void testDescendingKeySet() {
        // ----- normal (non‑null) backing map ---------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Explicit type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> safe = new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // The descendingKeySet should present the keys in reverse natural order.
        NavigableSet<Integer> descSet = safe.descendingKeySet();
        Iterator<Integer> it = descSet.iterator();

        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // The view must be live – removing a key via the set removes it from the map.
        assertTrue(descSet.remove(2));
        assertFalse(backing.containsKey(2));
        assertFalse(safe.containsKey(2));

        // Adding elements to the descendingKeySet is not supported (as per NavigableSet contract).
        try {
            descSet.add(4);
            fail("Expected UnsupportedOperationException when adding to descendingKeySet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- null backing map -----------------------------------------------
        // Explicit type arguments are also required when passing null
        ConcurrentNavigableMapNullSafe<Integer, String> safeNull = new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        NavigableSet<Integer> emptySet = safeNull.descendingKeySet();

        assertNotNull(emptySet);
        assertTrue(emptySet.isEmpty());
    }
}
