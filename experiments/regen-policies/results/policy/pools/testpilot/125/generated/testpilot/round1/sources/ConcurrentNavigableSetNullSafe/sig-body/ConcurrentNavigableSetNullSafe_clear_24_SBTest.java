package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code clear()} method of {@link ConcurrentNavigableSetNullSafe}.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a backing NavigableSet with some elements
        NavigableSet<String> backingSet = new TreeSet<>();
        backingSet.add("alpha");
        backingSet.add("beta");
        backingSet.add("gamma");

        // Wrap the backing set with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Pre‑condition checks
        assertFalse("Set should not be empty before clear()", nullSafeSet.isEmpty());
        assertEquals("Backing set should contain 3 elements before clear()", 3, backingSet.size());

        // Act: clear the set
        nullSafeSet.clear();

        // Assert: both the wrapper and the backing set are empty
        assertTrue("Set should be empty after clear()", nullSafeSet.isEmpty());
        assertTrue("Backing set should be empty after clear()", backingSet.isEmpty());

        // Act again on an already‑empty set to ensure no exception is thrown
        nullSafeSet.clear();

        // Final assertion – still empty
        assertTrue("Set should remain empty after second clear()", nullSafeSet.isEmpty());
    }
}
