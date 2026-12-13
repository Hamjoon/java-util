package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ConcurrentList_subList_26_SBTest {

    @Test
    public void testSubList() {
        // Arrange: create a ConcurrentList with a few elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Act & Assert: subList should throw UnsupportedOperationException
        try {
            List<Integer> sub = list.subList(0, 2);
            fail("Expected UnsupportedOperationException to be thrown by subList");
        } catch (UnsupportedOperationException expected) {
            // success – the method is not implemented as documented
        }
    }
}
