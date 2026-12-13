package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_first_17_STest {

    @Test
    public void testFirst() {
        // Case 1: empty set – the current implementation throws NoSuchElementException,
        // so we assert that behaviour.
        ConcurrentSkipListSet<Integer> emptyDelegate = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> emptySet = new ConcurrentNavigableSetNullSafe<>(emptyDelegate);
        assertThrows("first() should throw NoSuchElementException when the set is empty",
                NoSuchElementException.class, emptySet::first);

        // Case 2: non‑empty set – should return the smallest element according to natural ordering
        ConcurrentSkipListSet<Integer> delegate = new ConcurrentSkipListSet<>();
        delegate.add(5);
        delegate.add(2);
        delegate.add(9);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(delegate);
        assertEquals("first() must return the smallest element in the set",
                Integer.valueOf(2), set.first());
    }
}
