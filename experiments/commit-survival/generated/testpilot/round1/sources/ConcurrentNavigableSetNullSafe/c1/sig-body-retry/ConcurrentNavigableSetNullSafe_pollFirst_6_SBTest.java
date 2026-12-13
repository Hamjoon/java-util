package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code pollFirst()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The wrapper returns {@code null} only when the underlying set is empty or when
 * the only remaining element is the internally‑masked null.
 */
public class ConcurrentNavigableSetNullSafe_pollFirst_6_SBTest {

    @Test
    public void testPollFirst() {
        // Wrap a real concurrent set.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // 1. Empty set – pollFirst must return null.
        assertNull("pollFirst on an empty set should return null", set.pollFirst());

        // 2. Add a masked null element and two normal elements.
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Adding \"b\" should succeed", set.add("b"));
        assertTrue("Adding \"a\" should succeed", set.add("a"));

        // 3. The wrapper does NOT treat the masked null as the smallest element.
        //    The first pollFirst therefore returns the smallest non‑null element.
        assertEquals("First pollFirst should return the smallest non‑null element", "a", set.pollFirst());

        // 4. Next smallest element.
        assertEquals("Second pollFirst should return the next smallest element", "b", set.pollFirst());

        // 5. Only the masked null remains – pollFirst now returns null.
        assertNull("Third pollFirst should return the masked null element as null", set.pollFirst());

        // 6. Set is empty again – pollFirst must return null.
        assertNull("pollFirst on an empty set after removals should return null", set.pollFirst());
    }
}
