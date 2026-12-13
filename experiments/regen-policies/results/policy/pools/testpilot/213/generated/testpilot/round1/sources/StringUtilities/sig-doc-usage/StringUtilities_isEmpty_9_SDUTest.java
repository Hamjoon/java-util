package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_SDUTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // A string containing only whitespace is NOT empty (method checks length, not trim)
        assertFalse("whitespace string should not be empty", StringUtilities.isEmpty(" "));

        // A non‑empty string should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
    }
}
