package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_25_SBUTest {

    @Test
    public void testListIterator() {
        // Arrange: create a ConcurrentList with a few elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("A");
        list.add("B");
        list.add("C");

        // Act & Assert: the listIterator(int) method is not implemented and must throw
        try {
            list.listIterator(0);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message matches the implementation detail
            assertEquals("listIterator(index) not implemented for ConcurrentList", e.getMessage());
        }
    }
}
