package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#higher(Object)}.
 */
public class SealableNavigableSet_higher_16_STest {

    @Test
    public void testHigher() {
        // Create a mutable SealableNavigableSet backed by a TreeSet
        NavigableSet<Integer> backing = new TreeSet<>();
        // The concrete SealableNavigableSet class has two generic parameters:
        //   E – the element type
        //   C – the concrete NavigableSet implementation used as the backing store.
        // Explicitly specify both type arguments so the compiler can infer the correct constructor.
        SealableNavigableSet<Integer, NavigableSet<Integer>> set = new SealableNavigableSet<>(backing);

        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);

        // Normal higher() behavior
        assertEquals("higher(0) should be the smallest element", Integer.valueOf(1), set.higher(0));
        assertEquals("higher(2) should be the next element after 2", Integer.valueOf(3), set.higher(2));
        assertNull("higher(5) should be null because 5 is the greatest element", set.higher(5));
        assertEquals("higher(4) should be 5", Integer.valueOf(5), set.higher(4));

        // Verify that higher(null) throws NullPointerException (as per NavigableSet contract)
        try {
            set.higher(null);
            fail("higher(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Seal the set and ensure higher() still works (read‑only operations must remain functional)
        set.seal();
        assertEquals("After sealing, higher(2) should still be 3", Integer.valueOf(3), set.higher(2));
        assertNull("After sealing, higher(5) should still be null", set.higher(5));
    }
}
