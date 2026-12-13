package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class ConcurrentList_addAll_15_STest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // 1. Adding a non‑empty collection should modify the list and return true
        Collection<Integer> toAdd = Arrays.asList(10, 20, 30);
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when elements are added", changed);
        assertThat("List size should match the added collection size", list.size(), Matchers.is(toAdd.size()));
        assertThat("List should contain exactly the added elements (any order)", list,
                Matchers.containsInAnyOrder(10, 20, 30));

        // 2. Adding an empty collection should not modify the list and return false
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(empty);
        assertFalse("addAll should return false when the supplied collection is empty", unchanged);
        assertThat("List size should remain unchanged after adding an empty collection", list.size(),
                Matchers.is(toAdd.size()));
        assertThat("List contents should remain unchanged after adding an empty collection", list,
                Matchers.containsInAnyOrder(10, 20, 30));
    }
}
