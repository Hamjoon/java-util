package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_retainAll_13_SDUTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Retain only "apple" (different case) and "BANANA"
        Collection<String> retain = Arrays.asList("apple", "BANANA");
        boolean changed = set.retainAll(retain);

        // The set should have changed: "Cherry" removed, "Apple" and "Banana" kept
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain exactly 2 elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'Apple' (case‑insensitive)", set.contains("Apple"));
        assertTrue("Set should still contain 'Banana' (case‑insensitive)", set.contains("Banana"));
        assertFalse("Set should no longer contain 'Cherry'", set.contains("Cherry"));

        // Calling retainAll with the same collection again must not change the set
        boolean changedAgain = set.retainAll(retain);
        assertFalse("retainAll should report no change when the set already matches the collection", changedAgain);

        // Passing a null collection must throw NullPointerException
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
