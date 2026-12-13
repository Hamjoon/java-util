package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Tests the iterator() implementation of {@link CaseInsensitiveSet}.
 */
public class CaseInsensitiveSet_iterator_6_SBTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add values with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add("banana"));
        // Duplicates differing only by case must not be added.
        assertFalse(set.add("APPLE"));
        assertFalse(set.add("Banana"));
        assertTrue(set.add("Cherry"));

        // Verify the logical size (case‑insensitive uniqueness).
        assertEquals(3, set.size());

        // Obtain the iterator and collect the elements.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator should have returned exactly the three distinct elements,
        // preserving insertion order (Apple, banana, Cherry).
        List<String> expected = new ArrayList<>();
        expected.add("Apple");
        expected.add("banana");
        expected.add("Cherry");
        assertEquals("Iterator did not return the expected elements in order", expected, iterated);

        // Verify that calling next() after the iterator is exhausted throws NoSuchElementException.
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // Test iterator.remove(): remove the first element ("Apple").
        it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        assertEquals("Apple", first);
        it.remove();

        // After removal, the set should no longer contain "Apple" and size should be 2.
        assertEquals(2, set.size());
        assertFalse(set.contains("Apple"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("Cherry"));

        // Verify that calling remove() again without a preceding next() throws IllegalStateException.
        try {
            it.remove();
            fail("Expected IllegalStateException when calling remove() twice without next()");
        } catch (IllegalStateException ignored) {
            // expected
        }
    }
}
