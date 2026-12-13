package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Iterator;

public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_STest {

    @Test
    public void testDescendingKeySet() {
        // Arrange: create a backing map with a known order
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        // Wrap it with the null‑safe wrapper
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act: obtain the descending key set
        NavigableSet<Integer> descending = safe.descendingKeySet();

        // Assert: the set reflects the map's keys in reverse order
        assertEquals("Size should match number of entries", 3, descending.size());

        Iterator<Integer> it = descending.iterator();
        assertTrue("Iterator should have first element", it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertTrue("Iterator should have second element", it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue("Iterator should have third element", it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse("Iterator should be exhausted", it.hasNext());

        // The set should contain existing keys
        assertTrue(descending.contains(2));
        assertFalse(descending.contains(99));

        // Removing a key via the descending set must affect the underlying map
        assertTrue(descending.remove(2));
        assertEquals("Size should decrease after removal", 2, descending.size());
        assertNull("Removed key should no longer be in the map", safe.get(2));
        assertFalse("Set should no longer contain the removed key", descending.contains(2));

        // Adding a new entry to the map must be reflected in the descending set
        safe.put(4, "d");
        assertEquals("Size should increase after adding a new entry", 3, descending.size());
        Iterator<Integer> it2 = descending.iterator();
        assertEquals(Integer.valueOf(4), it2.next()); // new highest key appears first
        assertEquals(Integer.valueOf(3), it2.next());
        assertEquals(Integer.valueOf(1), it2.next());
    }
}
