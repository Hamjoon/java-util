package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;

public class ConcurrentList_removeAll_21_STest {

    @Test
    public void testRemoveAll() {
        // ----- Scenario 1: remove a subset of elements -----
        ConcurrentList<Integer> intList = new ConcurrentList<>();
        intList.addAll(Arrays.asList(1, 2, 3, 4, 5));

        Collection<Integer> toRemove = Arrays.asList(2, 4, 6); // 6 is not present
        boolean changed = intList.removeAll(toRemove);

        // The list should have been modified (elements 2 and 4 removed)
        assertTrue("removeAll should return true when the list is modified", changed);
        List<Integer> expectedAfterRemoval = Arrays.asList(1, 3, 5);
        assertEquals("List contents after removal are incorrect", expectedAfterRemoval, intList);

        // ----- Scenario 2: attempt to remove with an empty collection -----
        ConcurrentList<String> strList = new ConcurrentList<>();
        strList.addAll(Arrays.asList("a", "b", "c"));

        boolean unchanged = strList.removeAll(Collections.emptyList());

        // No change should have occurred
        assertFalse("removeAll should return false when the collection is empty", unchanged);
        assertEquals("List should remain unchanged when removing an empty collection", 3, strList.size());
        assertEquals("List contents should be unchanged", Arrays.asList("a", "b", "c"), strList);
    }
}
