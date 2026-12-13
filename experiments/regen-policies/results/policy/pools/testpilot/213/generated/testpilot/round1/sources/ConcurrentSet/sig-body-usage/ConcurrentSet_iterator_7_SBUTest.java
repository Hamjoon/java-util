package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentSet}.
 */
public class ConcurrentSet_iterator_7_SBUTest {

    @Test
    public void testIterator() {
        // Create a set and populate it with known values
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // 1. Verify that the iterator returns all elements (order is not guaranteed)
        Iterator<String> iterator = set.iterator();
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }
        assertThat("Iterator should return exactly the added elements",
                collected, Matchers.containsInAnyOrder("A", "B", "C"));

        // 2. Verify that the iterator's remove() method actually removes the element from the set
        Iterator<String> remover = set.iterator();
        assertTrue("Iterator should have a first element", remover.hasNext());
        String first = remover.next(); // remove the first element we encounter
        remover.remove();

        // After removal, the set should contain only the two remaining elements
        assertEquals("Set size should be reduced after iterator.remove()", 2, set.size());
        assertFalse("Removed element should no longer be present in the set", set.contains(first));

        // The remaining elements should be the other two original values
        List<String> remaining = new ArrayList<>();
        for (String s : set) {
            remaining.add(s);
        }
        // Build the expected list by excluding the removed element
        List<String> expected = new ArrayList<>();
        for (String s : new String[]{"A", "B", "C"}) {
            if (!s.equals(first)) {
                expected.add(s);
            }
        }
        assertThat("Remaining elements should match expected values after removal",
                remaining, Matchers.containsInAnyOrder(expected.toArray()));
    }
}
