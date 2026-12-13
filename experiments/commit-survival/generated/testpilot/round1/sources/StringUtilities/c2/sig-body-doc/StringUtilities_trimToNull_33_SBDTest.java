package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_trimToNull_33_SBDTest {

    @Test
    public void testTrimToNull() {
        // Null input should stay null
        assertNull(StringUtilities.trimToNull(null));

        // Empty or whitespace‑only strings should become null
        assertThat(StringUtilities.trimToNull(""), Matchers.nullValue());
        assertThat(StringUtilities.trimToNull("   "), Matchers.nullValue());
        assertThat(StringUtilities.trimToNull("\t\n\r "), Matchers.nullValue());

        // Strings with non‑whitespace characters should be trimmed but not become null
        assertEquals("abc", StringUtilities.trimToNull("abc"));
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("a b c", StringUtilities.trimToNull(" a b c "));
        assertEquals("test", StringUtilities.trimToNull("\t test\n"));
    }
}
