package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_addAll_8_STest {

    @Test
    public void testAddAll() {
        // 1. Normal addAll – collection contains new and duplicate elements
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.add(1));                     // initial element
        List<Integer> mixed = Arrays.asList(2, 3, 1); // 1 is duplicate
        boolean changed = set.addAll(mixed);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain exactly three distinct elements", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3)));

        // 2. Adding an empty collection – should not change the set and return false
        boolean unchanged = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty and no change occurs", unchanged);
        assertEquals("Set size must remain unchanged after adding empty collection", 3, set.size());

        // 3. Null collection – should throw NullPointerException (as per Set contract)
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
