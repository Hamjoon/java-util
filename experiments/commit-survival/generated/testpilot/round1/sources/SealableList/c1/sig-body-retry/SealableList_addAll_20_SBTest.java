package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_addAll_20_SBTest {

    @Test
    public void testAddAll() {
        // create a SealableList with some initial elements
        SealableList<Integer> list = new SealableList<Integer>(new ArrayList<Integer>());
        list.add(1);
        list.add(2);
        list.add(3);

        // ---- normal addAll with a non‑empty collection ----
        Collection<Integer> toAdd = Arrays.asList(9, 8);
        boolean changed = list.addAll(1, toAdd);   // insert after the first element

        // verify that the method reports a change
        assertTrue("addAll should return true when the collection is non‑empty", changed);
        // verify the new size
        assertEquals("List size should reflect the added elements", 5, list.size());
        // verify the order of elements
        List<Integer> expectedOrder = Arrays.asList(1, 9, 8, 2, 3);
        assertEquals("Elements should be inserted at the correct index", expectedOrder, list);

        // ---- addAll with an empty collection (no change) ----
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        // list content must stay the same
        assertEquals("List should remain unchanged after adding an empty collection", expectedOrder, list);
    }
}
