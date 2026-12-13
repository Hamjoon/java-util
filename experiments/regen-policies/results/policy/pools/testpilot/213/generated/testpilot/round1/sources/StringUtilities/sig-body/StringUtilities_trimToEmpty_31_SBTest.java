package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimToEmpty_31_SBTest {

    @Test
    public void testTrimToEmpty() {
        // null input should return an empty string
        assertEquals("", StringUtilities.trimToEmpty(null));

        // empty string stays empty
        assertEquals("", StringUtilities.trimToEmpty(""));

        // string containing only whitespace becomes empty
        assertEquals("", StringUtilities.trimToEmpty("   \t\n"));

        // leading and trailing whitespace is trimmed
        assertEquals("abc", StringUtilities.trimToEmpty("  abc  "));

        // string without surrounding whitespace is unchanged
        assertEquals("def", StringUtilities.trimToEmpty("def"));

        // original string reference is not altered
        String original = "  xyz";
        String trimmed = StringUtilities.trimToEmpty(original);
        assertEquals("xyz", trimmed);
        assertEquals("  xyz", original);
    }
}
