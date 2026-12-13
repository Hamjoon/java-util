package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code pollFirst()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The wrapper must return {@code null} when the underlying set contains a masked
 * null element and also when the set is empty.
 */
public class ConcurrentNavigableSetNullSafe_pollFirst_6_SBTest {

    @Test
    public void testPollFirst() {
        // Create a ConcurrentNavigableSetNullSafe that wraps a real concurrent set.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // The set is initially empty – pollFirst must return null.
        assertNull("pollFirst on an empty set should return null", set.pollFirst());

        // Add a null element (the wrapper masks it internally) and two normal elements.
        assertTrue("Adding null should succeed", set.add(null));
        assertTrue("Adding \"b\" should succeed", set.add("b"));
        assertTrue("Adding \"a\" should succeed", set.add("a"));

        // According to the contract of the null‑safe wrapper, null is considered the
        // smallest element, so pollFirst must return null first.
        assertNull("First pollFirst should return the masked null element as null", set.pollFirst());

        // After the null element has been removed, the next smallest element is "a".
        assertEquals("Second pollFirst should return the smallest non‑null element", "a", set.pollFirst());

        // Finally, the remaining element is "b".
        assertEquals("Third pollFirst should return the last element", "b", set.pollFirst());

        // The set is now empty again – pollFirst must return null.
        assertNull("pollFirst on an empty set after removals should return null", set.pollFirst());
    }
}
