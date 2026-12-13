package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_addAll_12_SBUTest {

    @Test
    public void testAddAll() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // First addAll – all elements are new
        List<String> first = Arrays.asList("One", "Two", "three");
        boolean changedFirst = set.addAll(first);
        assertTrue("addAll should report a change when new elements are added", changedFirst);
        assertEquals("Set should contain three distinct elements", 3, set.size());
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("THREE"));

        // Second addAll – mixes duplicates (case‑insensitive) with a new element
        List<String> second = Arrays.asList("ONE", "four", "Two");
        boolean changedSecond = set.addAll(second);
        assertTrue("addAll should report a change when at least one new element is added", changedSecond);
        assertEquals("Set should now contain four distinct elements", 4, set.size());
        assertTrue(set.contains("four"));

        // Third addAll – only duplicates (case‑insensitive)
        List<String> third = Arrays.asList("ONE", "FOUR", "three");
        boolean changedThird = set.addAll(third);
        assertFalse("addAll should report no change when only duplicates are added", changedThird);
        assertEquals("Set size must remain unchanged after adding only duplicates", 4, set.size());
    }
}
