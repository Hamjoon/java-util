package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // Act: add an element
        boolean addedFirst = list.add(42);
        boolean addedSecond = list.add(7);

        // Assert: add should return true and the elements should be present in order
        assertTrue("First add should return true", addedFirst);
        assertTrue("Second add should return true", addedSecond);
        assertEquals("List size should be 2 after two adds", 2, list.size());
        assertEquals("First element should be 42", Integer.valueOf(42), list.get(0));
        assertEquals("Second element should be 7", Integer.valueOf(7), list.get(1));
    }
}
