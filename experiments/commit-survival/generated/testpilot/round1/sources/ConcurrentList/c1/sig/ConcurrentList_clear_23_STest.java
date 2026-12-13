package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_clear_23_STest {

    @Test
    public void testClear() {
        // Arrange: create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Pre‑condition: list contains the expected number of elements
        assertEquals("List should contain 3 elements before clear", 3, list.size());

        // Act: clear the list
        list.clear();

        // Assert: size is zero and iterator reports no elements
        assertEquals("List should be empty after clear", 0, list.size());
        assertFalse("Iterator should have no next element after clear", list.iterator().hasNext());

        // Assert: list remains usable after being cleared
        list.add("delta");
        assertEquals("List should contain 1 element after adding post‑clear", 1, list.size());
        assertEquals("The element added after clear should be retrievable", "delta", list.get(0));

        // Additional sanity: clearing an already empty list does not affect size
        list.clear();
        assertEquals("Clearing an already empty list should keep size at 0", 0, list.size());
    }
}
