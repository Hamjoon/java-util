package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;

public class ConcurrentList_addAll_15_SUTest {

    @Test
    public void testAddAll() {
        // Create a ConcurrentList with an initial element
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");

        // Prepare a collection that includes a null element
        List<String> toAdd = Arrays.asList("second", null, "third");

        // Add the collection and verify the result
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when the collection adds elements", changed);
        assertEquals("List size should reflect the added elements", 4, list.size());

        // Verify order and presence of null
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertNull(list.get(2));
        assertEquals("third", list.get(3));

        // Adding an empty collection must return false and leave the list unchanged
        Collection<String> empty = Collections.emptyList();
        boolean emptyResult = list.addAll(empty);
        assertFalse("addAll should return false when adding an empty collection", emptyResult);
        assertEquals("List size should remain unchanged after adding empty collection", 4, list.size());
    }
}
