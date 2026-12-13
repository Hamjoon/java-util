package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CompactSet_retainAll_10_SBUTest {

    @Test
    public void testRetainAll() {
        // ----- Scenario 1: retain a subset, expect change -----
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        List<String> retain = Arrays.asList("b", "c", "d"); // "d" not present, "a" will be removed

        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly the retained elements", 
                     new CompactSet<>(Arrays.asList("b", "c")), set);

        // ----- Scenario 2: retain with identical collection, no change -----
        CompactSet<String> set2 = new CompactSet<>();
        set2.addAll(Arrays.asList("x", "y"));
        List<String> same = Arrays.asList("x", "y");

        boolean unchanged = set2.retainAll(same);
        assertFalse("retainAll should report no change when the set already matches the collection", unchanged);
        assertEquals("Set should remain unchanged", new CompactSet<>(Arrays.asList("x", "y")), set2);

        // ----- Scenario 3: retain with empty collection, set becomes empty -----
        CompactSet<Integer> intSet = new CompactSet<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        boolean cleared = intSet.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when clearing the set", cleared);
        assertTrue("Set should be empty after retaining an empty collection", intSet.isEmpty());
    }
}
