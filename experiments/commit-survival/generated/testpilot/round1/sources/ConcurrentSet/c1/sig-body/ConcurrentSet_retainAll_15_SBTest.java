package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // ----- basic retainAll that removes elements -----
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        List<String> toRetain = Arrays.asList("b", "c", "d"); // "d" is not in the set
        boolean changed = set.retainAll(toRetain);

        // retainAll should have removed "a" and returned true
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain exactly 2 elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'b'", set.contains("b"));
        assertTrue("Set should still contain 'c'", set.contains("c"));
        assertFalse("Set should no longer contain 'a'", set.contains("a"));

        // ----- retainAll with a collection that is a superset (no change) -----
        // Reset the set to original contents
        set.clear();
        set.addAll(Arrays.asList("x", "y", "z"));

        List<String> superset = Arrays.asList("x", "y", "z", "extra");
        boolean unchanged = set.retainAll(superset);

        // No elements were removed, so retainAll should return false and the set stay the same
        assertFalse("retainAll should report no change when collection is a superset", unchanged);
        assertEquals("Set size should remain unchanged", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y", "z")));

        // ----- retainAll with null argument should throw NullPointerException -----
        try {
            set.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
