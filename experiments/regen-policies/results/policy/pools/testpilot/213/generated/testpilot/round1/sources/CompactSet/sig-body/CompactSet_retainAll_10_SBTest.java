package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class CompactSet_retainAll_10_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a set with three distinct elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act 1: retain only elements that are also in the supplied collection
        boolean changed = set.retainAll(Arrays.asList(2, 3, 4));

        // Assert 1: the method reports a change, and the set now contains exactly 2 and 3
        assertTrue("retainAll should report that the set changed", changed);
        assertEquals("Set should now contain exactly two elements", 2, set.size());
        assertTrue("Set should contain 2", set.contains(2));
        assertTrue("Set should contain 3", set.contains(3));
        assertFalse("Set should no longer contain 1", set.contains(1));

        // Act 2: call retainAll with a collection that matches the current contents
        boolean unchanged = set.retainAll(Arrays.asList(2, 3));

        // Assert 2: no change is reported and the set remains unchanged
        assertFalse("retainAll should report no change when the collection matches the set", unchanged);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Act 3: retainAll with an empty collection should clear the set
        boolean cleared = set.retainAll(Collections.emptyList());

        // Assert 3: the set is now empty and the method reports a change
        assertTrue("retainAll should report a change when clearing the set", cleared);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());
    }
}
