package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_SDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Non‑empty strings should not be considered empty
        assertFalse("single space should not be empty", StringUtilities.isEmpty(" "));
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("string with newline should not be empty", StringUtilities.isEmpty("\n"));
        assertFalse("string with tab should not be empty", StringUtilities.isEmpty("\t"));
    }
}
