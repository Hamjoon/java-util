package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToEmpty_31_SUTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string, not null
        assertEquals("null input should become empty string", "", StringUtilities.trimToEmpty(null));

        // input consisting only of whitespace should be trimmed to empty
        assertEquals("whitespace only should become empty string", "", StringUtilities.trimToEmpty("   \t\n  "));

        // input with leading and trailing whitespace should be trimmed
        assertEquals("leading/trailing whitespace should be removed",
                "text",
                StringUtilities.trimToEmpty("  \ttext\n  "));

        // input with no surrounding whitespace should be returned unchanged
        assertEquals("already trimmed string should stay the same",
                "alreadyTrimmed",
                StringUtilities.trimToEmpty("alreadyTrimmed"));

        // input that is an empty string should stay empty
        assertEquals("empty string should stay empty",
                "",
                StringUtilities.trimToEmpty(""));
    }
}
