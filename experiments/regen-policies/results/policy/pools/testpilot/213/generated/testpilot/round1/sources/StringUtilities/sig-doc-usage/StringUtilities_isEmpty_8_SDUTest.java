package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_8_SDUTest {

    @Test
    public void testIsEmpty() {
        // Null and empty cases – should be true
        assertTrue("null should be considered empty", StringUtilities.isEmpty(null));
        assertTrue("empty string should be considered empty", StringUtilities.isEmpty(""));
        assertTrue("string with only spaces should be considered empty", StringUtilities.isEmpty("   "));
        assertTrue("string with only whitespace characters should be considered empty", StringUtilities.isEmpty("\t\n\r "));
        assertTrue("StringBuilder containing only whitespace should be considered empty",
                StringUtilities.isEmpty(new StringBuilder("  \t")));

        // Non‑empty cases – should be false
        assertFalse("non‑empty string should not be considered empty", StringUtilities.isEmpty("a"));
        assertFalse("string with non‑whitespace characters should not be considered empty", StringUtilities.isEmpty(" a "));
        assertFalse("StringBuilder with content should not be considered empty",
                StringUtilities.isEmpty(new StringBuilder("abc")));
    }
}
