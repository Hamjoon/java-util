package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentSet_retainAll_15_SBUTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals(3, set.size());

        // Act: retain only "two" (present) and "four" (absent)
        boolean changed = set.retainAll(Arrays.asList("two", "four"));

        // Assert: the set should have changed, contain only "two", and lose the others
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("two"));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("three"));

        // Act again: retain the same single element already present
        boolean changedAgain = set.retainAll(Collections.singleton("two"));

        // Assert: no change this time
        assertFalse("retainAll should report no change when the set already matches the collection", changedAgain);
        assertEquals(1, set.size());
        assertTrue(set.contains("two"));

        // Act: retain with an empty collection – should clear the set
        boolean cleared = set.retainAll(Collections.emptyList());

        // Assert: set is now empty and retainAll reported a change
        assertTrue("retainAll should report a change when the set becomes empty", cleared);
        assertTrue(set.isEmpty());
    }
}
