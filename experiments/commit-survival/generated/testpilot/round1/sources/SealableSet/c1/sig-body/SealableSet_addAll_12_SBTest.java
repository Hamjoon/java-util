package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableSet_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // create a SealableSet backed by a HashSet
        SealableSet<Integer> set = new SealableSet<>(new HashSet<>());

        // first addAll on an unsealed set should succeed
        List<Integer> first = Arrays.asList(1, 2, 3);
        boolean changed = set.addAll(first);
        assertTrue("addAll should report a change when elements are added", changed);
        assertEquals("Set should contain three elements after first addAll", 3, set.size());
        assertTrue("Set should contain element 2", set.contains(2));

        // adding the same collection again should report no change
        boolean unchanged = set.addAll(first);
        assertFalse("addAll should report no change when collection elements already exist", unchanged);
        assertEquals("Set size should remain unchanged", 3, set.size());

        // seal the set
        set.seal();

        // after sealing, addAll must throw an exception
        List<Integer> second = Arrays.asList(4, 5);
        try {
            set.addAll(second);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException e) {
            // expected path
            assertEquals("Set is sealed", e.getMessage());
        }

        // ensure the set content has not changed after the failed addAll
        assertEquals("Set size must remain unchanged after failed addAll on sealed set", 3, set.size());
        assertFalse("Set must not contain element 4 after failed addAll", set.contains(4));
    }
}
