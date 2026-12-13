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
        // Create a case‑insensitive set and add elements with mixed case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("One"));
        assertTrue(set.add("two"));
        assertTrue(set.add("THREE"));
        // Adding a duplicate with different case must not change the set.
        assertFalse(set.add("one"));   // duplicate of "One"
        assertFalse(set.add("TWO"));   // duplicate of "two"

        // Verify the iterator returns the elements in insertion order
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iterator should return exactly three elements", 3, iterated.size());
        assertEquals("One", iterated.get(0));
        assertEquals("two", iterated.get(1));
        assertEquals("THREE", iterated.get(2));

        // Test iterator.remove(): remove the element "two" (case‑insensitively)
        it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if (val.equalsIgnoreCase("two")) {
                it.remove();
            }
        }
        // After removal the set must contain only the remaining two elements.
        assertEquals(2, set.size());
        assertTrue(set.contains("One"));
        assertTrue(set.contains("THREE"));
        assertFalse(set.contains("two"));
        // Verify that a new iterator reflects the updated contents.
        it = set.iterator();
        List<String> afterRemoval = new ArrayList<>();
        while (it.hasNext()) {
            afterRemoval.add(it.next());
        }
        assertEquals(2, afterRemoval.size());
        assertEquals("One", afterRemoval.get(0));
        assertEquals("THREE", afterRemoval.get(1));
    }
}
