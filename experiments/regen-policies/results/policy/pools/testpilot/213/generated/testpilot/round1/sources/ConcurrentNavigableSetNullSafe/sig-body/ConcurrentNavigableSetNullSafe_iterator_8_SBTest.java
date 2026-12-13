package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code iterator()} implementation of {@link ConcurrentNavigableSetNullSafe}.
 * The iterator must correctly un‑mask a stored {@code null} value and support the
 * {@code remove()} operation.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SBTest {

    @Test
    public void testIterator() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a null element and two regular strings.
        assertTrue("null should be added", set.add(null));
        assertTrue("\"a\" should be added", set.add("a"));
        assertTrue("\"b\" should be added", set.add("b"));

        // Verify iterator returns all three elements (order is natural; null is considered the smallest).
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals("Iterator should return three elements", 3, collected.size());
        assertTrue("Result must contain null", collected.contains(null));
        assertTrue("Result must contain \"a\"", collected.contains("a"));
        assertTrue("Result must contain \"b\"", collected.contains("b"));

        // -----------------------------------------------------------------
        // Verify that the iterator's remove() correctly removes the element
        // that was just returned.
        // -----------------------------------------------------------------
        set.clear();
        assertTrue(set.add("x"));
        assertTrue(set.add(null));

        Iterator<String> it2 = set.iterator();
        // The first element returned will be null (the smallest element).
        String first = it2.next();
        assertNull("First element should be null", first);
        // Remove the element that was just returned.
        it2.remove();

        // After removal the set must no longer contain null and must contain only "x".
        assertFalse("Set must no longer contain null after removal", set.contains(null));
        assertTrue("Set must still contain \"x\"", set.contains("x"));
        assertEquals("Set size must be 1 after removal", 1, set.size());
    }
}
