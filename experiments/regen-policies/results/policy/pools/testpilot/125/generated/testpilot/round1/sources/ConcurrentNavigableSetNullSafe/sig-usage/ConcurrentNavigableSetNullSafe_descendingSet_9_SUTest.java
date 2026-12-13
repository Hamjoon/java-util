package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.Iterator;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_SUTest {

    @Test
    public void testDescendingSet() {
        // Create a set that allows nulls and add elements in natural order
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Obtain the descending view
        NavigableSet<String> descending = set.descendingSet();

        // Basic sanity checks
        assertNotNull("descendingSet() must not return null", descending);
        assertEquals("descending view must have same size as original", set.size(), descending.size());

        // Verify iteration order of the descending set (null first, then highest to lowest)
        List<String> expectedDescOrder = Arrays.asList(null, "C", "B", "A");
        List<String> actualDescOrder = new ArrayList<>();
        for (String s : descending) {
            actualDescOrder.add(s);
        }
        assertEquals("descendingSet iteration order is incorrect", expectedDescOrder, actualDescOrder);

        // Verify that the descending set is a live view: modifications affect the original set
        descending.add("D");

        // Original set should now contain the new element in natural order (null first, then A‑D)
        List<String> expectedOriginalOrder = Arrays.asList(null, "A", "B", "C", "D");
        List<String> actualOriginalOrder = new ArrayList<>(set);
        assertEquals("original set does not reflect addition via descending view", expectedOriginalOrder, actualOriginalOrder);

        // Descending view must also reflect the new element at the correct position (first, then C‑A, then null)
        List<String> expectedDescOrderAfterAdd = Arrays.asList("D", "C", "B", "A", null);
        List<String> actualDescOrderAfterAdd = new ArrayList<>(descending);
        assertEquals("descending view does not reflect addition correctly", expectedDescOrderAfterAdd, actualDescOrderAfterAdd);
    }
}
