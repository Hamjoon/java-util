package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_last_18_STest {

    @Test
    public void testLast() {
        // Create an empty null‑safe concurrent navigable set
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();

        // When the set is empty, last() must return null (null‑safe behavior)
        assertNull("last() should return null for an empty set", set.last());

        // Populate the set with a few values
        set.add(10);
        set.add(5);
        set.add(20);

        // The highest (last) element according to natural ordering should be 20
        assertEquals("last() should return the greatest element", Integer.valueOf(20), set.last());

        // Remove all elements and verify null‑safe behavior again
        set.clear();
        assertNull("last() should return null after clearing the set", set.last());
    }
}
