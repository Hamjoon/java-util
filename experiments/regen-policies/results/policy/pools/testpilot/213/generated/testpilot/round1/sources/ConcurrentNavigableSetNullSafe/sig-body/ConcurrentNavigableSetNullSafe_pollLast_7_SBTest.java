package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests the {@code pollLast()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies three scenarios:
 * <ul>
 *   <li>Polling an empty set returns {@code null}.</li>
 *   <li>Polling a set that contains only non‑null elements returns the highest element.</li>
 *   <li>Polling a set that contains a {@code null} element (which is masked internally) returns {@code null},
 *       and subsequent polls return the next highest non‑null element.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_pollLast_7_SBTest {

    @Test
    public void testPollLast() {
        // Use a real TreeSet as the backing set; it does not accept nulls,
        // but ConcurrentNavigableSetNullSafe masks nulls so they can be stored.
        NavigableSet<String> backingSet = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // 1. Empty set – pollLast should return null.
        assertNull("pollLast on an empty set should return null", set.pollLast());

        // 2. Set with a single non‑null element – pollLast should return that element.
        set.add("alpha");
        assertEquals("pollLast should return the only element present", "alpha", set.pollLast());

        // 3. Set with a non‑null element and a null element.
        //    According to the null‑masking contract, the masked null is considered
        //    greater than any real element, so pollLast must return null.
        set.add("beta");
        set.add(null);               // null is masked internally.
        assertNull("pollLast should return null when a masked null is present", set.pollLast());

        // After removing the masked null, the next highest element should be returned.
        assertEquals("After removing null, pollLast should return the next highest element",
                     "beta", set.pollLast());
    }
}
