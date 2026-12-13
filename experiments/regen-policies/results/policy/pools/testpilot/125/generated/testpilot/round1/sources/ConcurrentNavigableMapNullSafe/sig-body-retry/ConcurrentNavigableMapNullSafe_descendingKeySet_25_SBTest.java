package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_SBTest {

    @Test
    public void testDescendingKeySet() {
        // ----- Normal (non‑null) underlying map -----
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Explicit generic type arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> safe = new ConcurrentNavigableMapNullSafe<Integer, String>(base);
        NavigableSet<Integer> desc = safe.descendingKeySet();

        // The set should present the keys in reverse natural order.
        assertThat(desc, Matchers.contains(3, 2, 1));

        // Removing a key via the descendingKeySet must remove it from the underlying map.
        assertTrue(desc.remove(2));
        assertFalse(base.containsKey(2));
        assertEquals(2, desc.size());

        // Adding a new entry to the underlying map must be reflected in the view.
        base.put(4, "d");
        assertThat(desc.first(), Matchers.equalTo(4));

        // ----- Null underlying map (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<Integer, String> safeNull = new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        NavigableSet<Integer> descNull = safeNull.descendingKeySet();

        // The method must never return null; it should return an empty set instead.
        assertNotNull(descNull);
        assertTrue(descNull.isEmpty());
    }
}
