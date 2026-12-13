package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

public class ConcurrentList_subList_26_SBTest {

    @Test
    public void testSubList() {
        // Arrange: create a ConcurrentList with a couple of elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Act & Assert: subList should throw UnsupportedOperationException
        try {
            List<Integer> sub = list.subList(0, 2);
            fail("Expected UnsupportedOperationException to be thrown, but subList returned: " + sub);
        } catch (UnsupportedOperationException e) {
            // Verify the exception message matches the implementation detail
            assertEquals("subList not implemented for ConcurrentList", e.getMessage());
        }
    }
}
