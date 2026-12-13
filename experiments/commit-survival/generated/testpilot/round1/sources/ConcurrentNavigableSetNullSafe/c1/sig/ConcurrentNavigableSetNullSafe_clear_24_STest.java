package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#clear()}.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_STest {

    @Test
    public void testClear() {
        // Arrange: create a real underlying concurrent set and wrap it with the null‑safe wrapper
        ConcurrentSkipListSet<String> backingSet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate the set with a few elements
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));

        // Verify the set is not empty before clear
        assertFalse("Set should contain elements before clear()", set.isEmpty());
        assertEquals("Set should contain 3 elements before clear()", 3, set.size());

        // Act: clear the set
        set.clear();

        // Assert: the set is now empty and size is zero
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Set size should be 0 after clear()", 0, set.size());

        // Additional sanity: calling clear on an already empty set must not throw and remain empty
        set.clear();
        assertTrue("Set should remain empty after a second clear()", set.isEmpty());
        assertEquals("Set size should still be 0 after a second clear()", 0, set.size());
    }
}
