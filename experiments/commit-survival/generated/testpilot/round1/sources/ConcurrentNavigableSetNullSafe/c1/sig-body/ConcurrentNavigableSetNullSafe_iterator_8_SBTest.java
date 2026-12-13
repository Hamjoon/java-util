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

        // The underlying set is sorted, so the expected iteration order is:
        // null, "a", "b" (null is treated as the smallest element by the wrapper).
        Iterator<String> it = set.iterator();

        // Collect the elements returned by the iterator.
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Verify the iterator returns the elements in the expected order,
        // and that the null element is correctly unmasked.
        assertThat(iterated, Matchers.contains(null, "a", "b"));

        // Verify that the iterator's remove() works.
        // Re‑obtain an iterator, advance to the element "a", then remove it.
        it = set.iterator();
        assertEquals(null, it.next()); // first element is null
        assertEquals("a", it.next());  // second element is "a"
        it.remove();                  // remove "a"

        // After removal, the set should contain only null and "b".
        List<String> afterRemoval = new ArrayList<>();
        for (String s : set) {
            afterRemoval.add(s);
        }
        assertThat(afterRemoval, Matchers.contains(null, "b"));
        assertEquals(2, set.size());
        assertFalse(set.contains("a"));
    }
}
