package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link CaseInsensitiveSet#iterator()}.
 */
public class CaseInsensitiveSet_iterator_6_SDUTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add values that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate, different case
        set.add("Banana");  // duplicate, different case
        set.add("Cherry");

        // The set should contain only three distinct elements.
        assertEquals("Set should contain 3 distinct case‑insensitive values", 3, set.size());

        // Obtain the iterator and collect its elements.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must preserve the original case of the first inserted value
        // for each case‑insensitive key. Order is not guaranteed, so we use
        // containsInAnyOrder.
        assertThat("Iterator should return the original‑case values",
                iterated,
                Matchers.containsInAnyOrder("Apple", "banana", "Cherry"));

        // Verify that the iterator does not support removal.
        it = set.iterator(); // get a fresh iterator
        assertTrue("Iterator should have at least one element", it.hasNext());
        it.next(); // advance to first element
        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
