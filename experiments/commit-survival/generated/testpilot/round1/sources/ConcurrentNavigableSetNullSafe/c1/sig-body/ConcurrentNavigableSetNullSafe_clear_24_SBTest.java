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
        // Arrange: create a null‑safe navigable set backed by a concurrent skip‑list set
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a few elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify pre‑condition: the set contains the elements we added
        assertEquals("Pre‑condition size mismatch", 3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Act: clear the set
        set.clear();

        // Assert: the set should be empty and size should be zero
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be zero after clear()", 0, set.size());

        // Act again: clear an already empty set (should be a no‑op and not throw)
        set.clear();

        // Assert: still empty and size zero
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals("Size should remain zero after second clear()", 0, set.size());
    }
}
