package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_SBUTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty string
        assertTrue(StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));

        // Non‑empty strings
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("null"));
    }
}
