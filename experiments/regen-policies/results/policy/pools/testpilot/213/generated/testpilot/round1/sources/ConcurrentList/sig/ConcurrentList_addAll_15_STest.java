package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_15_STest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // Verify that adding an empty collection returns false and leaves the list unchanged
        List<Integer> empty = Collections.emptyList();
        boolean emptyResult = list.addAll(empty);
        assertFalse("addAll should return false for an empty collection", emptyResult);
        assertEquals("List size should remain 0 after adding empty collection", 0, list.size());

        // Add a non‑empty collection and verify the return value, size and order
        List<Integer> firstBatch = Arrays.asList(1, 2, 3);
        boolean firstResult = list.addAll(firstBatch);
        assertTrue("addAll should return true when elements are added", firstResult);
        assertEquals("List size should reflect added elements", 3, list.size());
        assertThat("List contents should match the added collection in order",
                list, Matchers.contains(1, 2, 3));

        // Add another collection and verify cumulative state
        List<Integer> secondBatch = Arrays.asList(4, 5);
        boolean secondResult = list.addAll(secondBatch);
        assertTrue("addAll should return true for subsequent non‑empty adds", secondResult);
        assertEquals("List size should be cumulative after second addAll", 5, list.size());
        assertThat("List should contain all elements in insertion order",
                list, Matchers.contains(1, 2, 3, 4, 5));

        // Verify that passing a null collection throws NullPointerException
        try {
            list.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
