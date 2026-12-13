package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class ConcurrentSet_retainAll_15_SUTest {

    @Test
    public void testRetainAll() {
        // Setup a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));

        // Retain only "two"
        Collection<String> retain = Collections.singleton("two");
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should contain the retained element", set.contains("two"));

        // Calling retainAll with the same collection again should report no change
        boolean changedAgain = set.retainAll(retain);
        assertFalse("retainAll should report no change when the set is already in the desired state", changedAgain);
        assertEquals("Set size should remain unchanged", 1, set.size());

        // Retain with an empty collection should clear the set
        boolean cleared = set.retainAll(Collections.emptySet());
        assertTrue("retainAll should report a change when clearing the set", cleared);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());

        // Retain on an already empty set should report no change
        boolean noChangeOnEmpty = set.retainAll(Collections.singleton("x"));
        assertFalse("retainAll on an empty set should report no change", noChangeOnEmpty);
        assertTrue("Set should remain empty", set.isEmpty());

        // Passing null should throw NullPointerException (consistent with Collection contract)
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when passing null to retainAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
