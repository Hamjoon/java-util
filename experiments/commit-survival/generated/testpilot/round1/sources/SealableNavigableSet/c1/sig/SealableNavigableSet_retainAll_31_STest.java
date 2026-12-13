package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_retainAll_31_STest {

    @Test
    public void testRetainAll() {
        // Create a SealableNavigableSet with some initial elements
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.addAll(Arrays.asList(1, 2, 3, 4));

        // Collection to retain – contains some existing elements and one new element
        Collection<Integer> toRetain = Arrays.asList(2, 4, 5);

        // retainAll should remove 1 and 3, keep 2 and 4, and return true because the set changed
        boolean changed = set.retainAll(toRetain);
        assertTrue("retainAll should report that the set was modified", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should contain 2 after retainAll", set.contains(2));
        assertTrue("Set should contain 4 after retainAll", set.contains(4));
        assertFalse("Set should not contain 1 after retainAll", set.contains(1));
        assertFalse("Set should not contain 3 after retainAll", set.contains(3));

        // Seal the set and verify that further modification attempts throw IllegalStateException
        set.seal(); // assuming SealableNavigableSet provides a public seal() method

        try {
            set.retainAll(Collections.singleton(2));
            fail("Expected IllegalStateException when calling retainAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
