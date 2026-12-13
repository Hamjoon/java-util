package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_higher_5_STest {

    @Test
    public void testHigher() {
        // Prepare a NavigableSet with known ordering.
        TreeSet<Integer> backingSet = new TreeSet<>(Arrays.asList(1, 3, 5, 7));
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Normal case: element present, should return the next higher element.
        assertEquals(Integer.valueOf(3), safeSet.higher(1));

        // Element not present: should return the least element greater than the argument.
        assertEquals(Integer.valueOf(5), safeSet.higher(4));

        // Highest element: there is no higher element, should return null.
        assertNull(safeSet.higher(7));

        // Null argument: the implementation is null‑safe and must return null rather than throwing NPE.
        assertNull(safeSet.higher(null));

        // Empty set case: higher should always return null.
        ConcurrentNavigableSetNullSafe<Integer> emptySafeSet = new ConcurrentNavigableSetNullSafe<>(new TreeSet<>());
        assertNull(emptySafeSet.higher(1));
        assertNull(emptySafeSet.higher(null));
    }
}
