package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // Create a ConcurrentSet and populate it with a mix of values, including null
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(null);

        // Verify initial contents
        assertEquals(4, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3, null)));

        // Prepare a collection that overlaps partially with the set
        List<Integer> retainCollection = new ArrayList<>(Arrays.asList(2, 3, 4, null));

        // First retainAll should modify the set and return true
        boolean changed = set.retainAll(retainCollection);
        assertTrue("retainAll should report a change", changed);

        // After retainAll the set should contain only the intersecting elements
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(2, 3, null)));
        assertFalse(set.contains(1));
        assertFalse(set.contains(4));

        // The collection passed to retainAll must remain unchanged
        assertEquals(Arrays.asList(2, 3, 4, null), retainCollection);

        // A second retainAll with the same collection should not change the set
        boolean changedAgain = set.retainAll(retainCollection);
        assertFalse("retainAll should report no change when set is already reduced", changedAgain);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(2, 3, null)));
    }
}
