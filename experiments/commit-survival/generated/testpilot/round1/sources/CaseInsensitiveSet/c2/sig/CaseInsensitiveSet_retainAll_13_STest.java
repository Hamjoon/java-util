package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#retainAll(Collection)}.
 */
public class CaseInsensitiveSet_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Arrange: create a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Collection to retain – contains different case variants and a non‑matching element
        List<String> toRetain = Arrays.asList("banana", "date", "APPLE");

        // Act: retain only the elements present in toRetain
        boolean changed = set.retainAll(toRetain);

        // Assert: the method should report a change (Cherry removed)
        assertTrue("retainAll should return true when the set is modified", changed);

        // The set must now contain only the two original elements that match case‑insensitively
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (original case preserved)", set.contains("Apple"));
        assertTrue("Set should still contain 'Banana' (original case preserved)", set.contains("Banana"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));

        // Verify that a subsequent retainAll with the same collection reports no further change
        boolean unchanged = set.retainAll(toRetain);
        assertFalse("retainAll should return false when the set is already in the desired state", unchanged);
    }
}
