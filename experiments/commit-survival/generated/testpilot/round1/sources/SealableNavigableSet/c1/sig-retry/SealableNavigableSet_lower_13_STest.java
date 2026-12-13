package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link SealableNavigableSet#lower(Object)}.
 */
public class SealableNavigableSet_lower_13_STest {

    @Test
    public void testLower() {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        NavigableSet<Integer> backing = new TreeSet<>();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal cases
        assertEquals("lower(4) should be 3", Integer.valueOf(3), set.lower(4));
        assertEquals("lower(6) should be 5", Integer.valueOf(5), set.lower(6));
        assertNull("lower(1) should be null (no element less than 1)", set.lower(1));
        assertNull("lower(0) should be null (no element less than 0)", set.lower(0));

        // The lower operation is read‑only, so it works regardless of whether the set is sealed.
        // (If the implementation provides a seal operation, it can be invoked here;
        // the test focuses on the contract of lower itself.)

        // Verify that passing null throws NullPointerException (as per NavigableSet contract)
        try {
            set.lower(null);
            fail("lower(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
