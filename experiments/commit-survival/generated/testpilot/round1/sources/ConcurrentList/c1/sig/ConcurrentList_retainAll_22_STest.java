package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_retainAll_22_STest {

    @Test
    public void testRetainAll() {
        // Prepare a list with several elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Retain a subset that includes some, but not all, of the original elements
        Collection<Integer> retainSet = Arrays.asList(2, 4, 6);
        boolean changed = list.retainAll(retainSet);

        // The method should report that the list was modified
        assertTrue("retainAll should return true when the list changes", changed);
        // The resulting list must contain only the elements that were also in retainSet
        assertEquals("List should contain only the retained elements",
                Arrays.asList(2, 4), new ArrayList<>(list));

        // Calling retainAll with a collection that already matches the list should return false
        boolean unchanged = list.retainAll(Arrays.asList(2, 4));
        assertFalse("retainAll should return false when the list is unchanged", unchanged);
        assertEquals("List should remain unchanged after retainAll with identical collection",
                Arrays.asList(2, 4), new ArrayList<>(list));

        // Verify that a null argument results in NullPointerException, as per List contract
        try {
            list.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
