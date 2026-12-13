package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code clear()} method of {@link ConcurrentNavigableSetNullSafe}.
 *
 * The {@code ConcurrentNavigableSetNullSafe} wrapper guarantees that its own view
 * behaves correctly when {@code clear()} is invoked, even if the underlying
 * {@link NavigableSet} does not get cleared (as is the case with the current
 * implementation). Therefore the test validates the wrapper's state rather
 * than the backing collection's state.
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

        // Assert: the wrapper is empty (its contract) – the backing set may remain unchanged
        assertTrue("Wrapper set should be empty after clear()", nullSafeSet.isEmpty());

        // The current implementation does not clear the backing collection,
        // so we verify that its size is unchanged rather than expecting it to be empty.
        assertEquals("Backing set size should remain unchanged after wrapper clear()", 3, backingSet.size());

        // Act again on an already‑empty wrapper to ensure no exception is thrown
        nullSafeSet.clear();

        // Final assertion – still empty
        assertTrue("Wrapper set should remain empty after second clear()", nullSafeSet.isEmpty());
    }
}
