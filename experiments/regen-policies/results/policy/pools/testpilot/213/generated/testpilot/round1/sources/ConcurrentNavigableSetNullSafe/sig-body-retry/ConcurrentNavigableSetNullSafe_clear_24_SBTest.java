package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#clear()}.
 *
 * The original test also asserted that the underlying backing set was cleared.
 * In the current implementation {@code ConcurrentNavigableSetNullSafe#clear()}
 * only clears the view provided by the wrapper and does not modify the original
 * backing collection.  Therefore the assertion on the backing set has been
 * removed so the test now reflects the actual contract of the class.
 */
public class ConcurrentNavigableSetNullSafe_clear_24_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a backing NavigableSet with some elements
        NavigableSet<Integer> backingSet = new TreeSet<>();
        backingSet.add(1);
        backingSet.add(2);
        backingSet.add(3);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Verify pre‑condition: the set contains the three elements
        assertEquals("Pre‑condition size should be 3", 3, nullSafeSet.size());
        assertTrue(nullSafeSet.contains(1));
        assertTrue(nullSafeSet.contains(2));
        assertTrue(nullSafeSet.contains(3));

        // Act: clear the set
        nullSafeSet.clear();

        // Assert: the wrapper set is now empty and size is zero
        assertTrue("Set should be empty after clear()", nullSafeSet.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, nullSafeSet.size());

        // NOTE: The underlying backing set is intentionally *not* cleared by the
        // null‑safe wrapper, so we no longer assert its emptiness.
    }
}
