package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NavigableSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_SBUTest {

    @Test
    public void testDescendingSet() {
        // create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // obtain the descending view
        NavigableSet<String> descending = set.descendingSet();

        // 1. verify iteration order of the descending set
        List<String> actualOrder = new ArrayList<>();
        for (String s : descending) {
            actualOrder.add(s);
        }
        List<String> expectedOrder = Arrays.asList(null, "C", "B", "A");
        assertEquals("Descending set should iterate as [null, C, B, A]", expectedOrder, actualOrder);

        // 2. verify that the descending view is backed by the original set
        assertTrue("Original set must contain B before removal", set.contains("B"));
        descending.remove("B");
        assertFalse("Original set must no longer contain B after removal via descending view", set.contains("B"));
        assertFalse("Descending view must no longer contain B after removal", descending.contains("B"));

        // 3. verify that modifications through the descending view affect the original set
        descending.add("D");
        assertTrue("Original set must contain D after addition via descending view", set.contains("D"));

        // 4. verify the new iteration order after the mutation
        List<String> afterMutation = new ArrayList<>();
        for (String s : descending) {
            afterMutation.add(s);
        }
        List<String> expectedAfterMutation = Arrays.asList(null, "D", "C", "A");
        assertEquals("Iteration order after mutation should be [null, D, C, A]",
                     expectedAfterMutation, afterMutation);
    }
}
