package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class CompactSet_retainAll_10_SUTest {

    @Test
    public void testRetainAll() {
        // Setup a set with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));

        // 1. Retain a collection that contains one existing element and one non‑existing element
        boolean changed = set.retainAll(Arrays.asList("two", "four"));
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain the retained element", set.contains("two"));
        assertFalse("Set should no longer contain 'one'", set.contains("one"));
        assertFalse("Set should no longer contain 'three'", set.contains("three"));

        // 2. Retain the same collection again – no change expected
        changed = set.retainAll(Collections.singleton("two"));
        assertFalse("retainAll should report no change when the set already matches the collection", changed);
        assertEquals("Set size should remain unchanged", 1, set.size());

        // 3. Retain an empty collection – the set should become empty
        changed = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when the set is cleared", changed);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());

        // 4. Retain an empty collection on an already empty set – no change expected
        changed = set.retainAll(Collections.emptyList());
        assertFalse("retainAll on an empty set with an empty collection should report no change", changed);
        assertTrue("Set should remain empty", set.isEmpty());

        // 5. Passing null should throw NullPointerException
        try {
            set.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
