package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CaseInsensitiveSet_removeAll_14_SBDUTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Hello", "World", "Test"));
        assertEquals("Initial size should be 3", 3, set.size());
        assertTrue("Set should contain \"hello\" case‑insensitively", set.contains("hello"));

        // Remove a subset using different capitalisation
        boolean changed = set.removeAll(Arrays.asList("HELLO", "test"));
        assertTrue("removeAll must return true when the set is modified", changed);
        assertEquals("Only one element should remain after removal", 1, set.size());
        assertTrue("Remaining element should be \"World\"", set.contains("World"));
        assertFalse("Set should no longer contain \"hello\"", set.contains("hello"));
        assertFalse("Set should no longer contain \"test\"", set.contains("test"));

        // Attempt to remove elements that are not present – should return false
        boolean notChanged = set.removeAll(Arrays.asList("foo", "bar"));
        assertFalse("removeAll must return false when nothing is removed", notChanged);
        assertEquals("Size must stay unchanged when nothing is removed", 1, set.size());

        // Passing a null collection must throw NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
