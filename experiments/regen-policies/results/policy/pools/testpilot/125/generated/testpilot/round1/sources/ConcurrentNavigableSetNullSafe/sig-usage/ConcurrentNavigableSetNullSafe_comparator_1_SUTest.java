package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_SUTest {

    @Test
    public void testComparator() {
        // ---- Scenario 1: set created with an explicit comparator (reverse order) ----
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);

        // The comparator returned by the set must be the same instance we supplied.
        assertSame("The comparator returned should be the one supplied at construction",
                reverse, reverseSet.comparator());

        // ---- Scenario 2: set created with natural ordering (no comparator supplied) ----
        // The class provides a no‑arg constructor that uses the natural ordering of the elements.
        ConcurrentNavigableSetNullSafe<Integer> naturalSet = new ConcurrentNavigableSetNullSafe<>();

        // For a naturally ordered set the comparator method must return null.
        assertNull("The comparator should be null when the set uses natural ordering",
                naturalSet.comparator());
    }
}
