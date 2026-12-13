package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_subList_26_SBTest {

    @Test
    public void testSubList() {
        // Arrange: create a ConcurrentList and populate it with a few elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Act & Assert: subList is not supported and must throw UnsupportedOperationException
        try {
            list.subList(0, 2);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify the exception message matches the implementation detail
            assertEquals("subList not implemented for ConcurrentList", e.getMessage());
        }
    }
}
