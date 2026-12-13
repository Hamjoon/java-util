package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_retainAll_13_SBUTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set with mixed‑case elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "THREE"));

        // 1️⃣ retain only "two" (different case) and a non‑present element "four"
        List<String> retainList = Arrays.asList("two", "four");
        boolean changed = set.retainAll(retainList);

        // The operation should have removed "One" and "THREE"
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain \"Two\" irrespective of case", set.contains("TWO"));
        assertFalse("Set should not contain \"One\"", set.contains("One"));
        assertFalse("Set should not contain \"THREE\"", set.contains("THREE"));

        // 2️⃣ calling retainAll with the same logical content should report no change
        boolean unchanged = set.retainAll(Collections.singletonList("tWo"));
        assertFalse("retainAll should report no change when the set already matches", unchanged);
        assertEquals("Set size must stay the same after a no‑op retainAll", 1, set.size());
        assertTrue("Set must still contain the element after no‑op retainAll", set.contains("two"));

        // 3️⃣ retainAll with an empty collection should clear the set
        boolean cleared = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when clearing the set", cleared);
        assertTrue("Set must be empty after retaining an empty collection", set.isEmpty());
    }
}
