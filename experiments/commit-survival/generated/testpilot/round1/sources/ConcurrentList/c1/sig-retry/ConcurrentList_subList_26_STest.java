package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubListUnsupported() {
        // Create and populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // ConcurrentList does not implement subList – it should throw
        // UnsupportedOperationException when the method is invoked.
        try {
            list.subList(3, 7);
            fail("Expected UnsupportedOperationException because subList is not implemented for ConcurrentList");
        } catch (UnsupportedOperationException ignored) {
            // Expected exception
        }

        // Verify that the original list is still intact after the failed subList call
        assertEquals("List size should remain unchanged", 10, list.size());
        for (int i = 0; i < 10; i++) {
            assertEquals(Integer.valueOf(i), list.get(i));
        }

        // Additional sanity checks: ensure other list operations still work
        list.set(0, 100);
        assertEquals(Integer.valueOf(100), list.get(0));

        list.remove(Integer.valueOf(5));
        assertEquals(9, list.size());
        assertFalse(list.contains(5));
    }
}
