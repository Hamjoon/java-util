package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentSet_retainAll_15_SUTest {

    @Test
    public void testRetainAll() {
        // Scenario 1: retain a subset, expect change
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        Collection<String> retain = Collections.singleton("two");
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should contain the retained element", set.contains("two"));

        // Scenario 2: retain the same collection, expect no change
        set.clear();
        set.addAll(Arrays.asList("a", "b"));
        Collection<String> same = Arrays.asList("a", "b");
        boolean changed2 = set.retainAll(same);
        assertFalse("retainAll should report no change when the set already matches the collection", changed2);
        assertEquals("Set size should remain unchanged", 2, set.size());
        assertTrue("Set should still contain all original elements", set.containsAll(same));

        // Scenario 3: passing null should throw NullPointerException
        try {
            set.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
