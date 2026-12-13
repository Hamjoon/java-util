package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_first_17_STest {

    @Test
    public void testFirstWhenEmpty() {
        // The underlying ConcurrentNavigableSetNullSafe throws NoSuchElementException
        // when first() is called on an empty set, so we verify that behavior.
        ConcurrentNavigableSetNullSafe<String> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertThrows("first() should throw NoSuchElementException when the set is empty",
                NoSuchElementException.class,
                emptySet::first);
    }

    @Test
    public void testFirstWhenNonEmpty() {
        // Verify that a non‑empty set returns the smallest element according to natural ordering
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(10);
        set.add(3);
        set.add(7);
        assertEquals("first() should return the smallest element", Integer.valueOf(3), set.first());
    }
}
