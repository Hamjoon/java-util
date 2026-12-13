package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_STest {

    @Test
    public void testIndexOf() {
        // Create an empty ConcurrentList and verify indexOf returns -1 for any element
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals(-1, list.indexOf("any"));

        // Populate the list with a mixture of values, including null
        list.add("alpha");
        list.add("beta");
        list.add(null);
        list.add("gamma");

        // Verify that indexOf returns the correct index for each present element
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(1, list.indexOf("beta"));
        assertEquals(2, list.indexOf(null));
        assertEquals(3, list.indexOf("gamma"));

        // Verify that indexOf returns -1 for an element that is not present
        assertEquals(-1, list.indexOf("delta"));

        // Add a duplicate element and ensure indexOf returns the first occurrence
        list.add("alpha"); // duplicate at the end
        assertEquals(0, list.indexOf("alpha"));

        // Remove the first element and verify that indexOf now points to the next occurrence
        list.remove(0);
        assertEquals(3, list.indexOf("alpha")); // original duplicate shifts to index 3 after removal

        // Verify that after removal, other elements have shifted correctly
        assertEquals(0, list.indexOf("beta"));
        assertEquals(1, list.indexOf(null));
        assertEquals(2, list.indexOf("gamma"));
    }
}
