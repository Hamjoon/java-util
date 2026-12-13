package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_iterator_6_SBDTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with mixed case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Apple"));   // first insertion, should be added
        assertTrue(set.add("banana"));  // first insertion, should be added

        // Adding the same strings with different case must be ignored
        assertFalse(set.add("APPLE"));
        assertFalse(set.add("Banana"));

        // Add a distinct element
        assertTrue(set.add("Cherry"));

        // Verify the logical size of the set (case‑insensitive uniqueness)
        assertEquals(3, set.size());

        // Iterate over the set and collect the values
        List<String> iterated = new ArrayList<>();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must return the original case of the first inserted value
        List<String> expected = Arrays.asList("Apple", "banana", "Cherry");
        assertEquals(expected, iterated);

        // Verify that the iterator's remove() method actually removes the element from the set
        it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("banana".equals(val)) {
                it.remove();
            }
        }
        assertEquals(2, set.size());
        assertFalse(set.contains("banana"));
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Cherry"));
    }
}
