package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_SUTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // A string containing only whitespace is considered empty by the current implementation
        assertTrue("whitespace string should be empty", StringUtilities.isEmpty(" "));

        // Regular non‑empty strings should return false
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("string \"null\" literal should not be empty", StringUtilities.isEmpty("null"));
    }
}
