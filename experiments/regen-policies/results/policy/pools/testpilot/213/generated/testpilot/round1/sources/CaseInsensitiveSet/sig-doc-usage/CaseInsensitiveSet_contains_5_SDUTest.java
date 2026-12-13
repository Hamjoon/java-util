package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SDUTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with a mix of values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add(null);

        // 1. Verify case‑insensitive matches
        assertTrue("Set should contain \"hello\" (different case)", set.contains("hello"));
        assertTrue("Set should contain \"HELLO\" (different case)", set.contains("HELLO"));
        assertTrue("Set should contain \"world\" (different case)", set.contains("WORLD"));

        // 2. Verify exact matches still work
        assertTrue("Set should contain the exact string \"Hello\"", set.contains("Hello"));
        assertTrue("Set should contain the exact string \"World\"", set.contains("World"));

        // 3. Verify null handling
        assertTrue("Set should contain null", set.contains(null));

        // 4. Verify non‑present values return false
        assertFalse("Set should not contain \"Goodbye\"", set.contains("Goodbye"));
        assertFalse("Set should not contain an integer", set.contains(123));

        // 5. Verify that a different type (e.g., StringBuilder) is not considered present
        assertFalse("Set should not contain a StringBuilder with same characters", set.contains(new StringBuilder("Hello")));
    }
}
