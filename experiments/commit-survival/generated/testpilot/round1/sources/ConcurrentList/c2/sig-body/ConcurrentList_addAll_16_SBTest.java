package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_16_SBTest {

    @Test
    public void testAddAll() {
        // Prepare a ConcurrentList with initial elements [1, 2, 3]
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        // 1) Insert a non‑empty collection at index 1
        List<Integer> toInsert = Arrays.asList(9, 8);
        boolean changed = list.addAll(1, toInsert);
        assertTrue("addAll should return true when elements are inserted", changed);
        assertEquals("List content after insertion is incorrect",
                Arrays.asList(1, 9, 8, 2, 3), list);

        // 2) Attempt to insert an empty collection at index 2
        boolean unchanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        // The list must remain unchanged after the empty insertion attempt
        assertEquals("List content should stay the same after inserting an empty collection",
                Arrays.asList(1, 9, 8, 2, 3), list);
    }
}
