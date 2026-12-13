package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_ceiling_4_STest {

    @Test
    public void testCeiling() {
        // Prepare an underlying concurrent navigable set with known ordering
        NavigableSet<Integer> underlying = new ConcurrentSkipListSet<>();
        underlying.add(1);
        underlying.add(3);
        underlying.add(5);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(underlying);

        // 1. Element greater than an existing element but not present – should return the next higher element
        Integer result = nullSafeSet.ceiling(2);
        assertEquals("Ceiling of 2 should be 3", Integer.valueOf(3), result);

        // 2. Element exactly present – should return the element itself
        result = nullSafeSet.ceiling(5);
        assertEquals("Ceiling of 5 should be 5", Integer.valueOf(5), result);

        // 3. Element greater than any in the set – should return null
        result = nullSafeSet.ceiling(6);
        assertNull("Ceiling of 6 should be null", result);

        // 4. Null argument – the null‑safe contract specifies that null returns null
        result = nullSafeSet.ceiling(null);
        assertNull("Ceiling of null should be null", result);
    }
}
