package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_STest {

    @Test
    public void testLast() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Verify that an empty set returns null instead of throwing an exception
        assertNull("last() should return null when the set is empty", set.last());

        // Populate the set with a few values
        set.add(10);
        set.add(3);
        set.add(7);

        // The natural ordering of Integer makes 10 the greatest element
        Integer last = set.last();
        assertNotNull("last() should not return null when the set has elements", last);
        assertEquals("last() should return the greatest element according to natural ordering", Integer.valueOf(10), last);

        // Remove the greatest element and verify that last() updates correctly
        set.remove(10);
        assertEquals("After removing the previous greatest element, last() should return the new greatest", Integer.valueOf(7), set.last());

        // Clear the set and confirm null is returned again
        set.clear();
        assertNull("last() should return null after the set is cleared", set.last());
    }
}
