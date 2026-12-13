package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_25_SBTest {

    @Test
    public void testListIterator() {
        // Arrange: create a ConcurrentList and populate it with a couple of elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");

        // Act & Assert: invoking listIterator(int) should throw the expected exception
        try {
            list.listIterator(0);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("listIterator(index) not implemented for ConcurrentList", e.getMessage());
        }
    }
}
