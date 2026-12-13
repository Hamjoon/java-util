package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimToEmpty_31_SBDTest {

    @Test
    public void testTrimToEmpty() {
        // null should become empty string
        assertEquals("null input should return empty string", "", StringUtilities.trimToEmpty(null));

        // already empty string stays empty
        assertEquals("empty string should stay empty", "", StringUtilities.trimToEmpty(""));

        // string with only whitespace becomes empty after trim
        assertEquals("whitespace-only string should become empty", "", StringUtilities.trimToEmpty("   \t\n"));

        // normal string with surrounding whitespace is trimmed
        assertEquals("string with surrounding whitespace should be trimmed",
                "hello", StringUtilities.trimToEmpty("  hello  "));

        // string without surrounding whitespace is unchanged
        assertEquals("string without surrounding whitespace should be unchanged",
                "world", StringUtilities.trimToEmpty("world"));
    }
}
