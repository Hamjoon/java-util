package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_higher_5_SUTest {

    @Test
    public void testHigher() {
        // Create a null‑safe navigable set and populate it with a mixture of null and integers.
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add(1);
        set.add(3);
        set.add(5);

        // 1. higher(null) – the implementation treats null as a non‑comparable element,
        //    therefore there is no element strictly greater than null.
        assertNull(set.higher(null));

        // 2. higher(1) – the smallest element greater than 1 is 3.
        assertEquals(Integer.valueOf(3), set.higher(1));

        // 3. higher(2) – 2 is not present; the method should still return the least element > 2, i.e., 3.
        assertEquals(Integer.valueOf(3), set.higher(2));

        // 4. higher(3) – should return 5.
        assertEquals(Integer.valueOf(5), set.higher(3));

        // 5. higher(5) – 5 is the greatest element, so there is no higher element.
        assertNull(set.higher(5));

        // 6. higher(10) – greater than any element in the set, also returns null.
        assertNull(set.higher(10));

        // 7. Verify behavior when the set contains only null.
        NavigableSet<Integer> onlyNull = new ConcurrentNavigableSetNullSafe<>();
        onlyNull.add(null);
        assertNull(onlyNull.higher(null));
    }
}
