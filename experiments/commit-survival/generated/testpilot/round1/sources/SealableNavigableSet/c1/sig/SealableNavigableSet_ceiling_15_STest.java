package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_ceiling_15_STest {

    @Test
    public void testCeiling() {
        // Create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.add(1);
        set.add(3);
        set.add(5);

        // Basic ceiling behavior before sealing.
        assertEquals(Integer.valueOf(3), set.ceiling(2)); // smallest element >= 2
        assertEquals(Integer.valueOf(3), set.ceiling(3)); // element equal to argument
        assertNull(set.ceiling(6));                       // no element >= 6

        // Seal the set – read‑only operations (including ceiling) must still work.
        set.seal();

        // Verify ceiling still works after sealing.
        assertEquals(Integer.valueOf(5), set.ceiling(4)); // smallest element >= 4
        assertEquals(Integer.valueOf(5), set.ceiling(5)); // element equal to argument
        assertNull(set.ceiling(10));                       // still no element >= 10

        // Verify that passing null throws NullPointerException (as per NavigableSet contract).
        try {
            set.ceiling(null);
            fail("Expected NullPointerException when calling ceiling(null)");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
