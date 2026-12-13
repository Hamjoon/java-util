package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_first_17_STest {

    @Test
    public void testFirst() {
        // Case 1: empty set – should return null instead of throwing NoSuchElementException
        ConcurrentSkipListSet<Integer> emptyDelegate = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> emptySet = new ConcurrentNavigableSetNullSafe<>(emptyDelegate);
        assertNull("first() must return null when the set is empty", emptySet.first());

        // Case 2: non‑empty set – should return the smallest element according to natural ordering
        ConcurrentSkipListSet<Integer> delegate = new ConcurrentSkipListSet<>();
        delegate.add(5);
        delegate.add(2);
        delegate.add(9);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(delegate);
        assertEquals("first() must return the smallest element in the set", Integer.valueOf(2), set.first());
    }
}
