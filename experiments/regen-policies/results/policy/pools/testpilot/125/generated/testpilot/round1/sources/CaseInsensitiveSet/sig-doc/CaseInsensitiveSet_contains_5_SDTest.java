package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SDTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and add a mixed‑case string
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");

        // The same logical value in different cases must be reported as present
        assertTrue("Set should contain \"hello\" (lower case)", set.contains("hello"));
        assertTrue("Set should contain \"HELLO\" (upper case)", set.contains("HELLO"));
        assertTrue("Set should contain \"HeLLo\" (mixed case)", set.contains("HeLLo"));

        // A different string must not be reported as present
        assertFalse("Set should not contain \"World\"", set.contains("World"));

        // Null is not a member of the set
        assertFalse("Set should not contain null", set.contains(null));

        // Non‑String objects should be handled normally (i.e., not found)
        assertFalse("Set should not contain an Integer", set.contains(123));
    }
}
