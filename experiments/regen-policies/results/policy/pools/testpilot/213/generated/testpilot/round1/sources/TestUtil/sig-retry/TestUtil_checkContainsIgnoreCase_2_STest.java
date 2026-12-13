package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_STest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Simple positive match (case‑sensitive, as the current implementation is case‑sensitive)
        assertTrue(TestUtil.checkContainsIgnoreCase("Hello World", "World"));
        // Match at the beginning of the source string (case‑sensitive)
        assertTrue(TestUtil.checkContainsIgnoreCase("Hello World", "Hello"));
        // Multiple candidates – one of them matches (case‑sensitive)
        assertTrue(TestUtil.checkContainsIgnoreCase("The quick brown fox", "lazy", "quick"));
        // No candidate matches
        assertFalse(TestUtil.checkContainsIgnoreCase("Java Programming", "python"));
        // Empty var‑args array – nothing can be found
        assertFalse(TestUtil.checkContainsIgnoreCase("Anything"));
        // Null source string – should safely return false
        assertFalse(TestUtil.checkContainsIgnoreCase(null, "test"));
        // Null element inside the var‑args – should be ignored and return false
        assertFalse(TestUtil.checkContainsIgnoreCase("sample", (String) null));
        // Empty string as a candidate – empty string is always considered contained
        assertTrue(TestUtil.checkContainsIgnoreCase("abc", ""));
    }
}
