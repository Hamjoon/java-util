package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_SDTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("Foo");

        // Collection to retain – contains "hello" (different case) and a value not present in the set
        Collection<String> retain = Arrays.asList("hello", "BAR");

        // retainAll should remove "World" and "Foo", keep "Hello", and return true (set changed)
        boolean changed = set.retainAll(retain);
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain 'Hello' (case‑insensitive)", set.contains("HELLO"));

        // Calling retainAll again with a collection that already matches the set should return false
        boolean changedAgain = set.retainAll(Collections.singletonList("HeLLo"));
        assertFalse("retainAll should report no change when the set already matches the collection", changedAgain);
        assertEquals("Set size should remain unchanged", 1, set.size());

        // Verify that a null argument causes NullPointerException
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
