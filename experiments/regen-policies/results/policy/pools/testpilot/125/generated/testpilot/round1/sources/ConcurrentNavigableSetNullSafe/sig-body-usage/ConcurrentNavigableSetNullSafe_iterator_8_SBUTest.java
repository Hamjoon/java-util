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
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SBUTest {

    @Test
    public void testIterator() {
        // Create a set that can hold null values safely
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set with a mix of normal values and a null
        set.add("A");
        set.add(null);
        set.add("B");

        // -----------------------------------------------------------------
        // 1. Verify that the iterator returns all elements, including null,
        //    and that the values are un‑masked (i.e., null is returned as null).
        // -----------------------------------------------------------------
        Iterator<String> iterator = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // The set is a NavigableSet, so the natural ordering is applied.
        // The exact order is not important for this test – we only care that
        // all three elements are present and that null is not transformed.
        assertThat(iterated, Matchers.containsInAnyOrder("A", "B", null));

        // -----------------------------------------------------------------
        // 2. Verify that the iterator's remove() method correctly removes the
        //    current element from the underlying set.
        // -----------------------------------------------------------------
        iterator = set.iterator();
        while (iterator.hasNext()) {
            String value = iterator.next();
            if ("A".equals(value)) {
                iterator.remove(); // remove "A" via the iterator
                break;
            }
        }

        // After removal, the set should no longer contain "A"
        assertFalse(set.contains("A"));
        // The size should now be 2 (null and "B")
        assertEquals(2, set.size());

        // Ensure the remaining elements are exactly null and "B"
        iterator = set.iterator();
        List<String> remaining = new ArrayList<>();
        while (iterator.hasNext()) {
            remaining.add(iterator.next());
        }
        assertThat(remaining, Matchers.containsInAnyOrder(null, "B"));
    }
}
