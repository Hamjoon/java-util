package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_SBTest {

    @Test
    public void testLast() {
        // Underlying concurrent skip‑list set (natural ordering)
        NavigableSet<String> underlying = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(underlying);

        // 1. Empty set – should throw NoSuchElementException
        try {
            set.last();
            fail("Expected NoSuchElementException when calling last() on an empty set");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // 2. Add several non‑null elements and verify the highest (last) element
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        assertEquals("cherry", set.last());

        // 3. Add a null element – null is masked internally and considered
        //    lower than any non‑null element, so the last element should still be "cherry"
        set.add(null);
        assertEquals("cherry", set.last());

        // 4. Clear the set and add only a null element – last() must return null
        set.clear();
        set.add(null);
        assertNull(set.last());
    }
}
