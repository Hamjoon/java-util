package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_ceiling_15_STest {

    @Test
    public void testCeiling() {
        // Create a SealableNavigableSet and populate it with a few integers
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal ceiling behavior
        assertEquals(Integer.valueOf(3), set.ceiling(2)); // 3 is the least element >= 2
        assertEquals(Integer.valueOf(5), set.ceiling(5)); // exact match returns the element itself
        assertNull(set.ceiling(6));                     // no element >= 6, should return null

        // Null argument should result in NPE (consistent with TreeSet behavior)
        try {
            set.ceiling(null);
            fail("Expected NullPointerException when calling ceiling(null)");
        } catch (NullPointerException ignored) {
            // expected
        }

        // After sealing the set, read‑only operations like ceiling must still work
        set.seal();
        assertEquals(Integer.valueOf(3), set.ceiling(2));
    }
}
