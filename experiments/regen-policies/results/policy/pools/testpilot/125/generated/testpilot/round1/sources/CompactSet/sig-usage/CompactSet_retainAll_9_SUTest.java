package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_retainAll_9_SUTest {

    @Test
    public void testRetainAll() {
        // ---- Scenario 1: retain a subset, expect change ----
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        boolean changed = set.retainAll(Arrays.asList(2, 3, 4));
        assertTrue("retainAll should report change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
        assertFalse(set.contains(1));

        // ---- Scenario 2: retain the same collection, no change ----
        CompactSet<String> set2 = new CompactSet<>();
        set2.addAll(Arrays.asList("a", "b"));
        changed = set2.retainAll(Arrays.asList("a", "b"));
        assertFalse("retainAll should report no change when set already matches collection", changed);
        assertEquals(2, set2.size());
        assertTrue(set2.containsAll(Arrays.asList("a", "b")));

        // ---- Scenario 3: retain an empty collection, set becomes empty ----
        CompactSet<Long> set3 = new CompactSet<>();
        set3.addAll(Arrays.asList(10L, 20L));
        changed = set3.retainAll(Collections.emptyList());
        assertTrue("retainAll should report change when all elements are removed", changed);
        assertTrue("Set should be empty after retaining an empty collection", set3.isEmpty());

        // ---- Scenario 4: null argument should throw NullPointerException ----
        CompactSet<Integer> set4 = new CompactSet<>();
        set4.add(5);
        try {
            set4.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
