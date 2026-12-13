package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_indexOf_9_STest {

    @Test
    public void testIndexOf() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Empty list should return -1 for any element, including null
        assertEquals(-1, list.indexOf("any"));
        assertEquals(-1, list.indexOf(null));

        // Populate the list with a mix of values, including a duplicate and a null
        list.add("alpha");   // index 0
        list.add(null);      // index 1
        list.add("beta");    // index 2
        list.add("alpha");   // index 3 (duplicate)

        // Verify that indexOf returns the first occurrence for each value
        assertEquals(0, list.indexOf("alpha"));   // first "alpha"
        assertEquals(1, list.indexOf(null));      // null element
        assertEquals(2, list.indexOf("beta"));    // "beta"
        assertEquals(-1, list.indexOf("gamma"));  // not present

        // Remove the first element and ensure indices are updated correctly
        list.remove(0); // removes the first "alpha"
        assertEquals(2, list.indexOf("alpha"));   // the duplicate has shifted to index 2
        assertEquals(0, list.indexOf(null));      // null is now at index 0

        // Simulate a modification after iteration (not truly concurrent but exercises internal state)
        for (String ignored : list) {
            // just iterate to force internal traversal logic
        }
        list.add("delta"); // append a new element
        assertEquals(3, list.indexOf("delta"));   // new element should be at the end
    }
}
