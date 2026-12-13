package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() {
        // Setup a ConcurrentList with initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // 1. retain a subset that is partially present – should modify the list and return true
        List<Integer> retainSubset = Arrays.asList(2, 3, 5);
        boolean changed = list.retainAll(retainSubset);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the retained elements", Arrays.asList(2, 3), list);

        // 2. retain the exact current contents – no change expected, method should return false
        boolean unchanged = list.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should report no change when the collection matches the list", unchanged);
        assertEquals("List should remain unchanged", Arrays.asList(2, 3), list);

        // 3. retain with an empty collection – list should become empty and return true
        boolean emptied = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", emptied);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());
    }
}
