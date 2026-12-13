package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link CaseInsensitiveSet}.
 */
public class CaseInsensitiveSet_iterator_6_STest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));
        assertTrue(set.add("banana"));
        // Adding a duplicate that differs only by case must not change the set.
        assertFalse(set.add("APPLE"));

        // Verify the logical size of the set.
        assertEquals(2, set.size());

        // Use the iterator to collect the elements.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must have returned exactly the two distinct elements.
        assertEquals(2, iterated.size());
        // The set is case‑insensitive, but it preserves the original case of the first
        // inserted value, so we expect "Apple" (not "APPLE") and "banana".
        assertTrue(iterated.contains("Apple"));
        assertTrue(iterated.contains("banana"));

        // Verify that the iterator's remove operation works.
        it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next(); // remove the first element
        it.remove();

        // After removal the set size must be reduced by one and the removed element
        // must no longer be present.
        assertEquals(1, set.size());
        assertFalse(set.contains(first));
        // The remaining element must be the one we did not remove.
        assertTrue(set.contains("banana") || set.contains("Apple"));
    }
}
