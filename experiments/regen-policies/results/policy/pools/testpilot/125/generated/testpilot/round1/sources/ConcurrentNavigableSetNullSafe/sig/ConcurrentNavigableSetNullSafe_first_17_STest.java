package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#first()}.
 */
public class ConcurrentNavigableSetNullSafe_first_17_STest {

    @Test
    public void testFirst() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Verify that first() returns null when the set is empty
        assertNull("first() should return null for an empty set", set.first());

        // Populate the set with several values
        set.add("b");
        set.add("a");
        set.add("c");

        // The natural ordering of strings makes "a" the smallest element
        assertEquals("first() should return the smallest element according to natural order", "a", set.first());

        // Remove all elements and verify null is returned again
        set.clear();
        assertNull("first() should return null after clearing the set", set.first());
    }
}
