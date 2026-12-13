package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_lower_2_SBUTest {

    @Test
    public void testLower() {
        // Create a null‑safe navigable set and populate it with a mixture of values,
        // including a null element.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(null);

        // 1. Standard case – element present in the set.
        // lower(3) should return the greatest element strictly less than 3, i.e., 1.
        assertEquals(Integer.valueOf(1), set.lower(3));

        // 2. Element not present – lower should still return the greatest element < argument.
        // lower(4) should return 3.
        assertEquals(Integer.valueOf(3), set.lower(4));

        // 3. Argument is the smallest non‑null element – there is nothing lower.
        // lower(1) should return null.
        assertNull(set.lower(1));

        // 4. Argument is null – null is treated as the lowest possible value,
        // so there can be no element lower than it.
        // Even though the set contains a null entry, lower(null) must return null.
        assertNull(set.lower(null));

        // 5. Argument smaller than any element (including null) – still null.
        // Using Integer.MIN_VALUE to be safe.
        assertNull(set.lower(Integer.MIN_VALUE));
    }
}
