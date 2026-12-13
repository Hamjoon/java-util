package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#trimToNull(String)}.
 */
public class StringUtilities_trimToNull_33_SDTest {

    @Test
    public void testTrimToNull() {
        // null input should return null
        assertNull("trimToNull(null) should be null", StringUtilities.trimToNull(null));

        // empty string should return null
        assertNull("trimToNull(\"\") should be null", StringUtilities.trimToNull(""));

        // whitespace only should return null
        assertNull("trimToNull(\"   \\t\\n\") should be null", StringUtilities.trimToNull("   \t\n"));

        // string with leading/trailing whitespace should be trimmed but not null
        String trimmed = StringUtilities.trimToNull("  hello world  ");
        assertNotNull("trimToNull should not return null for non‑empty after trim", trimmed);
        assertEquals("hello world", trimmed);

        // string with internal whitespace should preserve internal spaces
        String internal = StringUtilities.trimToNull("  foo   bar  ");
        assertEquals("foo   bar", internal);

        // string that becomes empty after trim (e.g., only spaces) should be null
        assertNull("trimToNull(\"   \") should be null", StringUtilities.trimToNull("   "));

        // string with no surrounding whitespace should be returned unchanged
        String unchanged = StringUtilities.trimToNull("noSpaces");
        assertSame("String without surrounding whitespace should be returned unchanged",
                "noSpaces", unchanged);
    }
}
