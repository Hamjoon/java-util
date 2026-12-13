package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollLast()}.
 */
public class ConcurrentNavigableSetNullSafe_pollLast_7_STest {

    @Test
    public void testPollLast() {
        // Create a null‑safe concurrent navigable set and populate it.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());

        // Add a few elements in non‑sorted order to verify ordering is handled internally.
        set.add("beta");
        set.add("alpha");
        set.add("gamma");

        // The natural ordering of strings should make "gamma" the last element.
        assertEquals("gamma", set.pollLast());
        // After removal the size should be reduced.
        assertEquals(2, set.size());

        // The new last element should now be "beta".
        assertEquals("beta", set.pollLast());
        assertEquals(1, set.size());

        // The remaining element is "alpha".
        assertEquals("alpha", set.pollLast());
        assertTrue(set.isEmpty());

        // When the set is empty, pollLast must return null (not throw).
        assertNull(set.pollLast());

        // Verify that calling pollLast on an empty set does not change its state.
        assertTrue(set.isEmpty());
    }
}
