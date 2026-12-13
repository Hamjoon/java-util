package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimToNull_33_STest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull("trimToNull(null) should be null", StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull("trimToNull(\"\") should be null", StringUtilities.trimToNull(""));

        // Whitespace‑only strings should return null
        assertNull("trimToNull(\"   \") should be null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n \\r\") should be null", StringUtilities.trimToNull("\t\n \r"));
        assertNull("trimToNull(\"\\u2003\") should be null (EM SPACE)", StringUtilities.trimToNull("\u2003"));

        // Strings with surrounding whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("xyz", StringUtilities.trimToNull("\txyz\n"));
        assertEquals("中", StringUtilities.trimToNull("  中  "));

        // Strings with internal whitespace should retain that whitespace
        assertEquals("a b c", StringUtilities.trimToNull("  a b c  "));
        assertEquals("a\tb", StringUtilities.trimToNull("\ta\tb\n"));
    }
}
