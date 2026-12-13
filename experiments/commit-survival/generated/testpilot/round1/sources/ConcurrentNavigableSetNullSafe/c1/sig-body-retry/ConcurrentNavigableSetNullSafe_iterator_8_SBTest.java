package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentNavigableSetNullSafe}.
 *
 * The {@link ConcurrentNavigableSetNullSafe} wrapper treats {@code null} as a
 * special sentinel value that is ordered *after* all non‑null elements.
 * Consequently the iteration order is the natural order of the non‑null
 * elements followed by the {@code null} element (if present).
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SBTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a concurrent skip‑list set.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a null element and two non‑null elements.
        assertTrue(set.add("b"));
        assertTrue(set.add(null));
        assertTrue(set.add("a"));

        // The underlying set is sorted, and the wrapper places null after all
        // non‑null elements, so the expected iteration order is:
        // "a", "b", null.
        Iterator<String> it = set.iterator();

        // Collect the elements returned by the iterator.
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Verify the iterator returns the elements in the expected order,
        // and that the null element is correctly unmasked.
        assertThat(iterated, Matchers.contains("a", "b", null));

        // Verify that the iterator's remove() works.
        // Re‑obtain an iterator, advance to the element "a", then remove it.
        it = set.iterator();
        assertEquals("a", it.next()); // first element is "a"
        it.remove();                  // remove "a"

        // After removal, the set should contain only "b" and null, in that order.
        List<String> afterRemoval = new ArrayList<>();
        for (String s : set) {
            afterRemoval.add(s);
        }
        assertThat(afterRemoval, Matchers.contains("b", null));
        assertEquals(2, set.size());
        assertFalse(set.contains("a"));
    }
}
