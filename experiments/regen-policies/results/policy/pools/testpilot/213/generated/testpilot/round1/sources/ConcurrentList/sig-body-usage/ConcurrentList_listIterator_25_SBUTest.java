package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_25_SBUTest {

    @Test
    public void testListIterator() {
        // Arrange: create a ConcurrentList with some elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("A");
        list.add("B");
        list.add("C");

        // Act & Assert: listIterator(int) is not implemented and must throw UnsupportedOperationException
        try {
            list.listIterator(0);
            fail("Expected UnsupportedOperationException when calling listIterator(0)");
        } catch (UnsupportedOperationException e) {
            // expected exception
            assertEquals("listIterator(index) not implemented for ConcurrentList", e.getMessage());
        }

        // Also verify that calling with a different valid index also throws the same exception
        try {
            list.listIterator(2);
            fail("Expected UnsupportedOperationException when calling listIterator(2)");
        } catch (UnsupportedOperationException e) {
            // expected exception
            assertEquals("listIterator(index) not implemented for ConcurrentList", e.getMessage());
        }

        // And verify that even an out‑of‑range index still results in the same UnsupportedOperationException
        try {
            list.listIterator(5);
            fail("Expected UnsupportedOperationException when calling listIterator(5)");
        } catch (UnsupportedOperationException e) {
            // expected exception
            assertEquals("listIterator(index) not implemented for ConcurrentList", e.getMessage());
        }
    }
}
