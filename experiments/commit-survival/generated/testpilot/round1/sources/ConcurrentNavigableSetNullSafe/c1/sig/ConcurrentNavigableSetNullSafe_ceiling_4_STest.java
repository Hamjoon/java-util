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
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(underlying);

        // 1. Element strictly greater than the argument
        Integer result = set.ceiling(2);
        assertEquals("Ceiling of 2 should be 3", Integer.valueOf(3), result);

        // 2. Element equal to an existing entry
        result = set.ceiling(5);
        assertEquals("Ceiling of 5 should be 5 (exact match)", Integer.valueOf(5), result);

        // 3. No element greater than or equal to the argument
        result = set.ceiling(6);
        assertNull("Ceiling of 6 should be null (no such element)", result);

        // 4. Null argument – the null‑safe contract specifies that null returns null
        result = set.ceiling(null);
        assertNull("Ceiling of null should be null (null‑safe behavior)", result);
    }
}
