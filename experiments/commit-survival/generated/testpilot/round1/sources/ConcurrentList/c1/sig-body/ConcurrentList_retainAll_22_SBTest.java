package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link ConcurrentList#retainAll(Collection)}.
 */
public class ConcurrentList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() {
        // --------------------------------------------------------------------
        // 1. Basic retainAll – list should keep only the elements present in the
        //    supplied collection and report that it was modified.
        // --------------------------------------------------------------------
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        Collection<Integer> retain = Arrays.asList(2, 3, 5);
        boolean changed = list.retainAll(retain);

        assertTrue("retainAll should report a change when elements are removed", changed);
        assertThat("List should contain only the retained elements",
                list, Matchers.containsInAnyOrder(2, 3));
        assertEquals("List size should be 2 after retainAll", 2, list.size());

        // --------------------------------------------------------------------
        // 2. retainAll with a collection that matches the current contents – no
        //    change should be reported and the list must stay the same.
        // --------------------------------------------------------------------
        Collection<Integer> same = Arrays.asList(2, 3);
        changed = list.retainAll(same);
        assertFalse("retainAll should report no change when the collection matches the list", changed);
        assertThat("List should remain unchanged", list, Matchers.containsInAnyOrder(2, 3));
        assertEquals("List size should still be 2", 2, list.size());

        // --------------------------------------------------------------------
        // 3. retainAll with an empty collection – the list should become empty
        //    and report a change.
        // --------------------------------------------------------------------
        changed = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", changed);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());
    }
}
