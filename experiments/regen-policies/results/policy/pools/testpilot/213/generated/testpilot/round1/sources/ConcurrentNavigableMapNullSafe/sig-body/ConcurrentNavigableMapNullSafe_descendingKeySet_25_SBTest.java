package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SBTest {

    @Test
    public void testDescendingKeySet() {
        // ----- Scenario 1: underlying map is a real ConcurrentNavigableMap -----
        ConcurrentSkipListMap<Integer, String> realMap = new ConcurrentSkipListMap<>();
        realMap.put(1, "a");
        realMap.put(2, "b");
        realMap.put(3, "c");

        ConcurrentNavigableMapNullSafe<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<>(realMap);
        NavigableSet<Integer> descendingSet = safeMap.descendingKeySet();

        // Verify descending order
        assertArrayEquals(new Integer[]{3, 2, 1}, descendingSet.toArray());

        // Removing via the descending set must affect the underlying map
        assertTrue(descendingSet.remove(3));
        assertFalse(realMap.containsKey(3));
        assertFalse(descendingSet.contains(3));

        // Adding a new entry to the map must be reflected in the descending set
        safeMap.put(4, "d");
        assertEquals(Integer.valueOf(4), descendingSet.first());

        // ----- Scenario 2: underlying map is null (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<Integer, String> nullSafeMap = new ConcurrentNavigableMapNullSafe<>(null);
        NavigableSet<Integer> emptySet = nullSafeMap.descendingKeySet();

        assertNotNull("descendingKeySet should never be null", emptySet);
        assertTrue("descendingKeySet of a null‑backed map must be empty", emptySet.isEmpty());
    }
}
