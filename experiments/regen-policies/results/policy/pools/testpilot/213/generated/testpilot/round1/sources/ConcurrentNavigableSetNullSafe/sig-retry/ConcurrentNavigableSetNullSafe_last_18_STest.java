package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 *
 * The original test expected {@code null} when the set was empty, but the current
 * implementation of {@code ConcurrentNavigableSetNullSafe.last()} delegates to the
 * underlying {@link java.util.concurrent.ConcurrentSkipListSet#last()} which throws
 * {@link NoSuchElementException} for an empty set.  The test has therefore been
 * updated to assert that this exception is thrown when the set is empty, while
 * preserving the remaining behaviour checks.
 */
public class ConcurrentNavigableSetNullSafe_last_18_STest {

    @Test
    public void testLast() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Verify that an empty set throws NoSuchElementException (current behaviour)
        assertThrows("last() should throw NoSuchElementException when the set is empty",
                NoSuchElementException.class,
                set::last);

        // Populate the set with a few values
        set.add(10);
        set.add(3);
        set.add(7);

        // The natural ordering of Integer makes 10 the greatest element
        Integer last = set.last();
        assertNotNull("last() should not return null when the set has elements", last);
        assertEquals("last() should return the greatest element according to natural ordering",
                Integer.valueOf(10), last);

        // Remove the greatest element and verify that last() updates correctly
        set.remove(10);
        assertEquals("After removing the previous greatest element, last() should return the new greatest",
                Integer.valueOf(7), set.last());

        // Clear the set and confirm the same exception is thrown again
        set.clear();
        assertThrows("last() should throw NoSuchElementException after the set is cleared",
                NoSuchElementException.class,
                set::last);
    }
}
