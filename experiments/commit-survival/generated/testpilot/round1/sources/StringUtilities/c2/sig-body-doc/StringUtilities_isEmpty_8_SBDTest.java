package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_8_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // empty string
        assertTrue(StringUtilities.isEmpty(""));

        // strings that contain only whitespace characters
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));

        // non‑empty strings
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty("  a  "));

        // CharSequence implementations other than String
        StringBuilder sb = new StringBuilder();
        assertTrue(StringUtilities.isEmpty(sb));          // empty builder
        sb.append(" ");                                   // whitespace only
        assertTrue(StringUtilities.isEmpty(sb));
        sb.append("x");                                   // now contains a non‑whitespace char
        assertFalse(StringUtilities.isEmpty(sb));
    }
}
