package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#addAll(int, Collection)}.
 */
public class ConcurrentList_addAll_16_STest {

    @Test
    public void testAddAll() {
        // Prepare a ConcurrentList with some initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Prepare a collection to insert
        List<Integer> toAdd = new ArrayList<>();
        toAdd.add(4);
        toAdd.add(5);

        // Insert at index 1
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should return true when elements are added", changed);
        assertEquals("List size after insertion should be 5", 5, list.size());

        // Verify the order of elements
        List<Integer> expected = new ArrayList<>();
        expected.add(1);
        expected.add(4);
        expected.add(5);
        expected.add(2);
        expected.add(3);
        assertEquals("List contents after insertion are not as expected", expected, list);

        // Now try adding an empty collection – should return false and leave list unchanged
        Collection<Integer> empty = new ArrayList<>();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size must remain unchanged after adding empty collection", 5, list.size());
        assertEquals("List contents must remain unchanged after adding empty collection", expected, list);
    }
}
