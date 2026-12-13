package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_addAll_15_SBUTest {

    @Test
    public void testAddAll() {
        // Create a ConcurrentList with an initial element
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("initial");

        // 1. Add a non‑empty collection and verify the return value and ordering
        List<String> firstBatch = Arrays.asList("alpha", "beta", "gamma");
        boolean changed = list.addAll(firstBatch);
        assertTrue("addAll should return true when the list changes", changed);
        assertEquals("List size should be initial + firstBatch size", 4, list.size());
        assertEquals("First element should remain unchanged", "initial", list.get(0));
        assertEquals("Second element should be firstBatch[0]", "alpha", list.get(1));
        assertEquals("Third element should be firstBatch[1]", "beta", list.get(2));
        assertEquals("Fourth element should be firstBatch[2]", "gamma", list.get(3));

        // 2. Add an empty collection – should return false and not modify the list
        List<String> empty = Collections.emptyList();
        boolean unchanged = list.addAll(empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size must stay the same after adding empty collection", 4, list.size());

        // 3. Add a collection containing a null element – verify null is stored correctly
        List<String> withNull = Arrays.asList("delta", null, "epsilon");
        boolean nullAdded = list.addAll(withNull);
        assertTrue("addAll should return true when null elements are added", nullAdded);
        assertEquals("List size should reflect the added elements", 7, list.size());
        assertEquals("Element after previous batch should be 'delta'", "delta", list.get(4));
        assertNull("The next element should be null", list.get(5));
        assertEquals("Last added element should be 'epsilon'", "epsilon", list.get(6));
    }
}
