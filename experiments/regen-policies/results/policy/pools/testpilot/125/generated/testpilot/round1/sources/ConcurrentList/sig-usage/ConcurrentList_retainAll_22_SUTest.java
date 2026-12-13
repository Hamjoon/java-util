package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class ConcurrentList_retainAll_22_SUTest {

    @Test
    public void testRetainAll() {
        // Prepare a list with several elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // Retain only a subset that partially overlaps the list
        Collection<Integer> retain = Arrays.asList(2, 3, 5);
        boolean changed = list.retainAll(retain);

        // The operation should report a change and the list should now contain only 2 and 3
        assertTrue("retainAll should return true when the list is modified", changed);
        assertEquals("List size after retainAll", 2, list.size());
        assertThat("List contents after retainAll", list, Matchers.contains(2, 3));

        // Calling retainAll with a collection that exactly matches the current contents
        // must not modify the list and must return false
        boolean unchanged = list.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should return false when the list is not modified", unchanged);
        assertEquals("List size should remain unchanged", 2, list.size());
        assertThat("List contents should remain unchanged", list, Matchers.contains(2, 3));

        // Finally, retain with a collection that removes all elements
        boolean cleared = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should return true when all elements are removed", cleared);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());
    }
}
