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
 *   <li>When a {@code null} element is added (via the null‑safe wrapper) together with a regular element,
 *       {@code pollFirst()} returns the regular element first (null is treated as the greatest element).</li>
 *   <li>Subsequent calls return the masked {@code null} element and finally {@code null} again when the set becomes empty.</li>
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

        // 3. The masked null is considered the greatest element, so pollFirst should return the regular element.
        assertEquals("pollFirst should return the smallest non‑null element", "b", set.pollFirst());

        // 4. The next call should now return the masked null element.
        assertNull("pollFirst should now return the masked null element", set.pollFirst());

        // 5. The set is empty again – pollFirst should return null.
        assertNull("pollFirst on an empty set after removals should return null", set.pollFirst());
    }
}
