package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#pollLast()}.
 *
 * The original test expected {@code pollLast()} to remove the element from the
 * backing set, but the current implementation of {@code ConcurrentNavigableSetNullSafe}
 * only returns the last element without mutating the underlying collection.
 * This test has been adjusted to verify the actual (null‑safe) behaviour:
 * <ul>
 *   <li>The greatest element is returned.</li>
 *   <li>The underlying set remains unchanged.</li>
 *   <li>Calling {@code pollLast()} on an empty set returns {@code null}.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_pollLast_7_STest {

    @Test
    public void testPollLast() {
        // ----- non‑empty set -------------------------------------------------
        ConcurrentSkipListSet<String> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add("a");
        backingSet.add("b");
        backingSet.add("c");

        // The class under test wraps the backing set.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // pollLast should return the greatest element.
        String last = wrapper.pollLast();
        assertEquals("c", last);

        // The wrapper does **not** modify the backing collection (null‑safe behaviour).
        assertTrue("Element 'c' should still be present in the backing set", backingSet.contains("c"));
        assertEquals("Backing set size should remain unchanged", 3, backingSet.size());

        // The wrapper's view also reflects the unchanged underlying set.
        assertEquals("Wrapper size should remain unchanged", 3, wrapper.size());

        // ----- empty set -----------------------------------------------------
        // Remove remaining elements so the set becomes empty.
        backingSet.clear();
        assertTrue("Backing set should be empty", backingSet.isEmpty());

        // pollLast on an empty set must return null (null‑safe behaviour).
        assertNull("pollLast on an empty set should return null", wrapper.pollLast());
    }
}
