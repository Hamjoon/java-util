package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

public class CompactSet_retainAll_10_STest {

    @Test
    public void testRetainAll() {
        // Create a CompactSet with several elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);

        // 1️⃣ Retain a subset (including an element not present in the set)
        Collection<Integer> retainSubset = Arrays.asList(2, 3, 5);
        boolean changed = set.retainAll(retainSubset);

        // The set should have been modified (1 and 4 removed)
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should contain 2 after retainAll", set.contains(2));
        assertTrue("Set should contain 3 after retainAll", set.contains(3));

        // 2️⃣ Retain the exact current contents – no change expected
        boolean unchanged = set.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should report no change when the collection matches the set", unchanged);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // 3️⃣ Retain with an empty collection – the set should become empty
        boolean cleared = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when clearing the set", cleared);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());
    }
}
