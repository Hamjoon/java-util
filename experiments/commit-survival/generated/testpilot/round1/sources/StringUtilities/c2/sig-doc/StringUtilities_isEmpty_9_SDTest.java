package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue(StringUtilities.isEmpty(""));

        // Strings containing any character (including whitespace) are not empty
        assertFalse(StringUtilities.isEmpty(" "));
        assertFalse(StringUtilities.isEmpty("\n"));
        assertFalse(StringUtilities.isEmpty("test"));
        assertFalse(StringUtilities.isEmpty("  leading and trailing  "));
    }
}
