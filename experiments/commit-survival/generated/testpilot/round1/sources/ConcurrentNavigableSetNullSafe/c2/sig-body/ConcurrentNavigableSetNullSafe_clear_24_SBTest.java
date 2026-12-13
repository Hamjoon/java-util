package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#clear()}.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a ConcurrentNavigableSetNullSafe wrapping a real concurrent set
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a few elements
        assertTrue(nullSafeSet.add(1));
        assertTrue(nullSafeSet.add(2));
        assertTrue(nullSafeSet.add(3));

        // Verify the set is populated
        assertEquals("Pre‑condition: set should contain three elements", 3, nullSafeSet.size());
        assertFalse("Pre‑condition: set should not be empty", nullSafeSet.isEmpty());

        // Act: clear the set
        nullSafeSet.clear();

        // Assert: the set is now empty and size is zero
        assertEquals("After clear, size must be zero", 0, nullSafeSet.size());
        assertTrue("After clear, set must be empty", nullSafeSet.isEmpty());

        // Additional sanity: adding after clear works as expected
        assertTrue(nullSafeSet.add(42));
        assertEquals("Set should contain the newly added element", 1, nullSafeSet.size());
        assertTrue("Set should contain the element 42", nullSafeSet.contains(42));
    }
}
