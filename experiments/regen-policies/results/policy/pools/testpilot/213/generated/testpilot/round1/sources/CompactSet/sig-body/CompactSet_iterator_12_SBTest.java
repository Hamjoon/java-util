package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CompactSet#iterator()}.
 */
public class CompactSet_iterator_12_SBTest {

    @Test
    public void testIterator() {
        // Create a CompactSet and populate it with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Obtain the iterator
        Iterator<String> it = set.iterator();

        // Verify that the iterator reports elements correctly
        assertTrue("Iterator should have at least one element", it.hasNext());

        // Collect elements returned by the iterator
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            String element = it.next();
            // Ensure no duplicate elements are returned
            assertFalse("Duplicate element returned by iterator: " + element, iterated.contains(element));
            iterated.add(element);
        }

        // The iterator should have visited exactly the elements we added
        assertEquals("Iterator did not return the expected number of elements", set.size(), iterated.size());
        assertTrue("Iterator missed element 'alpha'", iterated.contains("alpha"));
        assertTrue("Iterator missed element 'beta'", iterated.contains("beta"));
        assertTrue("Iterator missed element 'gamma'", iterated.contains("gamma"));

        // Verify that remove() works via the iterator
        // Re‑obtain iterator to remove a specific element
        it = set.iterator();
        while (it.hasNext()) {
            if ("beta".equals(it.next())) {
                it.remove(); // remove "beta" from the set
                break;
            }
        }

        // After removal, the set should no longer contain "beta"
        assertFalse("Set should not contain 'beta' after iterator.remove()", set.contains("beta"));
        assertEquals("Set size should be decremented after removal", 2, set.size());

        // Verify that the iterator on an empty set behaves correctly
        CompactSet<Integer> emptySet = new CompactSet<>();
        Iterator<Integer> emptyIt = emptySet.iterator();
        assertFalse("Iterator on empty set should have no elements", emptyIt.hasNext());
    }
}
