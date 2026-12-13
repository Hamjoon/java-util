package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the behavior of {@link ConcurrentSet#iterator()}.
 * The iterator is weakly‑consistent: it reflects elements that are present
 * at the time of iteration, including those added after the iterator was created.
 * The iterator is read‑only (remove() not supported).
 */
public class ConcurrentSet_iterator_7_SUTest {

    @Test
    public void testIterator() {
        // Arrange: create a set with three elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Act: obtain an iterator, then modify the set after the iterator is created
        Iterator<String> snapshotIt = set.iterator();
        set.add("D"); // this element may appear in the iterator (weakly‑consistent)

        // Collect elements returned by the iterator
        List<String> iterated = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }

        // Assert: iterator reflects all four elements (order is undefined)
        assertEquals("Iterator should contain exactly four elements", 4, iterated.size());
        assertThat("Iterator should contain A, B, C and D (any order)",
                iterated, Matchers.containsInAnyOrder("A", "B", "C", "D"));

        // Verify that the iterator is read‑only (remove() throws UnsupportedOperationException)
        Iterator<String> it2 = set.iterator();
        assertTrue("Iterator should have at least one element", it2.hasNext());
        it2.next(); // advance to first element
        try {
            it2.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
