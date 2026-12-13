package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SUTest {

    @Test
    public void testDescendingKeySet() {
        // --------------------------------------------------------------------
        // 1. Build a non‑empty map and wrap it with the null‑safe implementation.
        // --------------------------------------------------------------------
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // --------------------------------------------------------------------
        // 2. Obtain the descending key set and verify its order.
        // --------------------------------------------------------------------
        NavigableSet<Integer> descSet = safeMap.descendingKeySet();
        assertNotNull("descendingKeySet must not be null", descSet);
        assertEquals("Unexpected size of descendingKeySet", 3, descSet.size());

        // The iterator should return keys in descending order: 3, 2, 1
        assertThat(descSet, Matchers.contains(3, 2, 1));

        // --------------------------------------------------------------------
        // 3. Mutate the view (remove a key) and verify that the underlying map
        //    reflects the change and that the view updates accordingly.
        // --------------------------------------------------------------------
        assertTrue("Removing an existing key should return true", descSet.remove(2));
        assertFalse("Key 2 should no longer be present in the map", safeMap.containsKey(2));
        assertEquals("Size after removal should be 2", 2, descSet.size());
        assertThat(descSet, Matchers.contains(3, 1));

        // --------------------------------------------------------------------
        // 4. Add a new entry to the underlying map and ensure the view sees it
        //    in the correct (descending) position.
        // --------------------------------------------------------------------
        safeMap.put(4, "four");
        assertEquals("Size after adding a new entry should be 3", 3, descSet.size());
        assertThat(descSet, Matchers.contains(4, 3, 1));

        // --------------------------------------------------------------------
        // 5. Verify that an empty map yields an empty descendingKeySet.
        // --------------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(new ConcurrentSkipListMap<>());
        NavigableSet<Integer> emptyDescSet = emptySafeMap.descendingKeySet();
        assertNotNull("descendingKeySet on empty map must not be null", emptyDescSet);
        assertTrue("descendingKeySet on empty map should be empty", emptyDescSet.isEmpty());
    }
}
