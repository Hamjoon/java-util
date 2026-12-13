package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;

/**
 * Tests for {@link ConcurrentList#addAll(int, Collection)}.
 */
public class ConcurrentList_addAll_16_STest {

    @Test
    public void testAddAll() {
        // Prepare a list with initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // 1. Normal insertion of a non‑empty collection
        List<Integer> toAdd = Arrays.asList(10, 20);
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should report that the list changed", changed);
        assertEquals("List size should reflect added elements", 5, list.size());
        assertEquals("List content should reflect insertion at index 1",
                Arrays.asList(1, 10, 20, 2, 3), list);

        // 2. Insertion of an empty collection – should not change the list
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should report no change when adding an empty collection", unchanged);
        assertEquals("List size must remain unchanged after adding empty collection", 5, list.size());
        assertEquals("List content must remain unchanged after adding empty collection",
                Arrays.asList(1, 10, 20, 2, 3), list);

        // 3. Invalid index – should throw IndexOutOfBoundsException
        try {
            list.addAll(10, toAdd);
            fail("Expected IndexOutOfBoundsException for index beyond list size");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
