package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the iterator() implementation of {@link ConcurrentNavigableSetNullSafe}.
 *
 * The original test expected {@code null} to be the first element returned by the iterator.
 * In the current implementation {@code null} is treated as the *largest* element,
 * therefore it appears last in the natural ordering of the underlying set.
 * This test has been updated to reflect that behaviour.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SBTest {

    @Test
    public void testIterator() {
        // Create a null‑safe concurrent navigable set and add elements, including null.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("a"));
        assertTrue(set.add(null));
        assertTrue(set.add("b"));

        // Verify the set reports the correct size and contains the expected elements.
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));

        // Obtain an iterator and collect the elements in iteration order.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The internal ordering of a ConcurrentNavigableSet is natural order.
        // The null‑safe wrapper treats null as the *largest* element, so we expect
        // "a", "b", then null.
        assertThat(iterated, Matchers.contains("a", "b", null));

        // Test the remove() operation of the iterator.
        // Re‑obtain the iterator, advance to the last element (null) and remove it.
        it = set.iterator();
        String element = null;
        while (it.hasNext()) {
            element = it.next();
            if (element == null) {
                it.remove();   // remove the null element via iterator
                break;
            }
        }

        // After removal, the set should no longer contain null and its size should be 2.
        assertEquals(2, set.size());
        assertFalse(set.contains(null));
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
    }
}
