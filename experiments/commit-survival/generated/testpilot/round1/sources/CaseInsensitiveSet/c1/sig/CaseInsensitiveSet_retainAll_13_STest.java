package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Arrange: create a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Collection to retain – includes different case variants and a non‑matching element
        List<String> toRetain = Arrays.asList("banana", "date", "APPLE");

        // Act: retain only the elements present in toRetain
        boolean changed = set.retainAll(toRetain);

        // Assert: retainAll should report a change (Cherry removed)
        assertTrue("retainAll should return true when the set is modified", changed);

        // The set should now contain only the case‑insensitive matches: Apple and Banana
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (case‑insensitive)", set.contains("Apple"));
        assertTrue("Set should still contain 'Banana' (case‑insensitive)", set.contains("Banana"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));
        assertFalse("Set should not contain the unrelated element 'date'", set.contains("date"));

        // Verify that a second call with the same collection reports no further change
        boolean secondCall = set.retainAll(toRetain);
        assertFalse("retainAll should return false when the set is already in the desired state", secondCall);
    }
}
