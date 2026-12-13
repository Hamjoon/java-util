package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SDTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with a few strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");

        // Exact case – should be found
        assertTrue("Exact case should be found", set.contains("Hello"));
        assertTrue("Exact case should be found", set.contains("World"));

        // Different case – should still be found because the set is case‑insensitive
        assertTrue("Different case should be found", set.contains("hello"));
        assertTrue("Different case should be found", set.contains("HELLO"));
        assertTrue("Different case should be found", set.contains("world"));
        assertTrue("Different case should be found", set.contains("WoRlD"));

        // A string that was never added – should not be found
        assertFalse("Unadded string should not be found", set.contains("Foo"));

        // Non‑String object – should not be found (the set only stores Strings)
        assertFalse("Non‑String object should not be found", set.contains(123));

        // Null handling – the set does not contain null unless it was explicitly added
        assertFalse("Null should not be found when not added", set.contains(null));
        set.add(null);
        assertTrue("Null should be found after being added", set.contains(null));
    }
}
