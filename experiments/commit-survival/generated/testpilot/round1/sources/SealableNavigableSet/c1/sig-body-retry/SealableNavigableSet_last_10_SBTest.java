package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableSet#last()}.
 */
public class SealableNavigableSet_last_10_SBTest {

    @Test
    public void testLast() {
        // ----- non‑empty set -------------------------------------------------
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<Integer>());
        set.add(5);
        set.add(10);
        set.add(3);

        // The highest element should be returned.
        assertEquals(Integer.valueOf(10), set.last());

        // ----- empty set -----------------------------------------------------
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(new TreeSet<Integer>());

        try {
            emptySet.last();
            fail("Expected NoSuchElementException when calling last() on an empty SealableNavigableSet");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }
    }
}
