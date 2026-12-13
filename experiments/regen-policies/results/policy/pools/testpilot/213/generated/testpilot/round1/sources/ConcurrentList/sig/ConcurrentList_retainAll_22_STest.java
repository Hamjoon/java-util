package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link ConcurrentList#retainAll(Collection)}.
 */
public class ConcurrentList_retainAll_22_STest {

    @Test
    public void testRetainAll() {
        // 1. Basic retainAll where the list is changed
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 2, 4));

        Collection<Integer> retain = Arrays.asList(2, 4, 5);
        boolean changed = list.retainAll(retain);

        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("List size after retainAll should be 3", 3, list.size());
        // Expected order is the original order of the retained elements
        assertThat(list, contains(2, 2, 4));

        // 2. retainAll where nothing is removed (no change)
        ConcurrentList<String> list2 = new ConcurrentList<>();
        list2.addAll(Arrays.asList("a", "b", "c"));
        Collection<String> retainAll = Arrays.asList("a", "b", "c", "d");
        boolean unchanged = list2.retainAll(retainAll);
        assertFalse("retainAll should report no change when all elements are retained", unchanged);
        assertThat(list2, contains("a", "b", "c"));

        // 3. retainAll with a null collection should throw NPE
        ConcurrentList<Double> list3 = new ConcurrentList<>();
        list3.addAll(Arrays.asList(1.0, 2.0));
        try {
            list3.retainAll(null);
            fail("retainAll should throw NullPointerException when the argument collection is null");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 4. retainAll with an empty collection should clear the list
        ConcurrentList<Integer> list4 = new ConcurrentList<>();
        list4.addAll(Arrays.asList(10, 20, 30));
        boolean cleared = list4.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when the list is cleared", cleared);
        assertTrue("List should be empty after retaining an empty collection", list4.isEmpty());
    }
}
