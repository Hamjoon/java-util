package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_subList_26_SBTest {

    /**
     * The current implementation of {@link ConcurrentList} does not support the {@code subList}
     * operation and throws {@link UnsupportedOperationException}. This test verifies that
     * behaviour rather than exercising a functional sub‑list view.
     */
    @Test
    public void testSubListUnsupported() {
        // Create and populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Verify that calling subList throws the expected exception
        try {
            list.subList(3, 7);
            fail("Expected UnsupportedOperationException because subList is not implemented");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Additional sanity checks – the original list should remain unchanged
        assertEquals("Original list size should stay 10", 10, list.size());
        for (int i = 0; i < 10; i++) {
            assertEquals(Integer.valueOf(i), list.get(i));
        }

        // Verify that other invalid arguments also result in the same exception
        try {
            list.subList(-1, 5);
            fail("Expected UnsupportedOperationException for negative fromIndex");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            list.subList(2, 11);
            fail("Expected UnsupportedOperationException for toIndex beyond size");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            list.subList(5, 3);
            fail("Expected UnsupportedOperationException for fromIndex > toIndex");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
