package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link CaseInsensitiveSet}.
 * The iterator should reflect the case‑insensitive uniqueness of the set,
 * preserve the original case of the first inserted element, and support
 * the optional {@code remove()} operation.
 */
public class CaseInsensitiveSet_iterator_6_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("One"));
        // Adding a duplicate with different case must be ignored
        assertFalse(set.add("ONE"));
        assertTrue(set.add("Two"));
        assertEquals("Set should contain exactly two distinct elements", 2, set.size());

        // Act: obtain an iterator and collect the elements it yields
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert: iterator returns the original case of the first insertion
        // and preserves insertion order (LinkedHashMap semantics)
        assertThat("Iterator should return elements in insertion order with original case",
                iterated, Matchers.contains("One", "Two"));

        // Verify that remove() works correctly
        it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next(); // should be "One"
        it.remove(); // remove "One" via iterator
        assertEquals("Set size should be decremented after iterator.remove()", 1, set.size());
        assertFalse("Set should no longer contain the removed element", set.contains(first));

        // Verify that calling remove() before next() throws IllegalStateException
        it = set.iterator();
        try {
            it.remove();
            fail("Calling iterator.remove() before next() must throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // Verify that the remaining element is still present and iterable
        assertTrue(set.contains("Two"));
        it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("Remaining element should be 'Two'", "Two", it.next());
        assertFalse(it.hasNext());
    }
}
