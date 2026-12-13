package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class ConcurrentSet_iterator_7_STest {

    @Test
    public void testIterator() {
        // Arrange: create a ConcurrentSet with known elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain an iterator and walk through the set
        Iterator<String> iterator = set.iterator();
        Set<String> iteratedElements = new HashSet<>();

        while (iterator.hasNext()) {
            String element = iterator.next();
            iteratedElements.add(element);
            // Remove one element via the iterator to verify remove() works
            if ("beta".equals(element)) {
                iterator.remove();
            }
        }

        // Assert: iterator visited all original elements
        Set<String> expectedElements = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        assertEquals("Iterator should have visited every element that was in the set", expectedElements, iteratedElements);

        // Assert: the element removed via iterator is no longer in the set
        assertFalse("Element 'beta' should have been removed via iterator", set.contains("beta"));
        assertTrue("Element 'alpha' should still be present", set.contains("alpha"));
        assertTrue("Element 'gamma' should still be present", set.contains("gamma"));

        // Assert: iterator reports no further elements
        assertFalse("Iterator should report no more elements after full traversal", iterator.hasNext());

        // Additional sanity check: the set size reflects the removal
        assertEquals("Set size should be 2 after removing one element", 2, set.size());
    }
}
