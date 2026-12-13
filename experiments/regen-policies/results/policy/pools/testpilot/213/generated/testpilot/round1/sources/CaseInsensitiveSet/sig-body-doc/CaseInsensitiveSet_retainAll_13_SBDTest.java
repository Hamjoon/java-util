package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_SBDTest {

    @Test
    public void testRetainAll() {
        // Prepare a case‑insensitive set with mixed‑case elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Collection to retain – uses different case variations
        Collection<String> retain = Arrays.asList("apple", "CHERRY");

        // First retainAll should modify the set
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report modification", changed);
        assertEquals("Set should contain only two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (case‑insensitive match)", set.contains("Apple"));
        assertTrue("Set should still contain 'Cherry' (case‑insensitive match)", set.contains("Cherry"));
        assertFalse("Set should no longer contain 'Banana'", set.contains("Banana"));

        // Second retainAll with the same collection should report no change
        boolean changedAgain = set.retainAll(retain);
        assertFalse("retainAll should report no modification when set is already reduced", changedAgain);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Verify that passing null throws NullPointerException
        try {
            set.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
