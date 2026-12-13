package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code pollFirst()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies that:
 * <ul>
 *   <li>When the underlying set is empty, {@code pollFirst()} returns {@code null}.</li>
 *   <li>When a {@code null} element is added (via the null‑safe wrapper), {@code pollFirst()} returns {@code null}
 *       and removes the element from the set.</li>
 *   <li>Subsequent calls return the next element in order, and finally {@code null} again when the set becomes empty.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_pollFirst_6_SBTest {

    @Test
    public void testPollFirst() {
        // Create a null‑safe wrapper around a real concurrent navigable set.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // 1. Empty set – pollFirst should return null.
        assertNull("pollFirst on an empty set should return null", set.pollFirst());

        // 2. Add a null element (which the wrapper masks) and a regular element.
        set.add(null);
        set.add("b");

        // 3. The masked null is considered the smallest element, so pollFirst should return null.
        assertNull("pollFirst should return null for the masked null element", set.pollFirst());

        // 4. The next call should return the remaining element ("b").
        assertEquals("pollFirst should now return the next element", "b", set.pollFirst());

        // 5. The set is empty again – pollFirst should return null.
        assertNull("pollFirst on an empty set after removals should return null", set.pollFirst());
    }
}
