package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimLength_14_SDUTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals("trimLength(null) should be 0", 0, StringUtilities.trimLength(null));

        // Empty string and whitespace‑only strings should also return 0
        assertEquals("trimLength(\"\") should be 0", 0, StringUtilities.trimLength(""));
        assertEquals("trimLength(\"   \") should be 0", 0, StringUtilities.trimLength("   "));
        assertEquals("trimLength(\"\\t\\n \\r\") should be 0", 0, StringUtilities.trimLength("\t\n \r"));

        // Strings with leading/trailing whitespace should be trimmed before length is measured
        assertEquals("trimLength(\"  abc\") should be 3", 3, StringUtilities.trimLength("  abc"));
        assertEquals("trimLength(\"abc  \") should be 3", 3, StringUtilities.trimLength("abc  "));
        assertEquals("trimLength(\"  abc  \") should be 3", 3, StringUtilities.trimLength("  abc  "));
        assertEquals("trimLength(\"\\t\\nabc\\r\\n\") should be 3", 3, StringUtilities.trimLength("\t\nabc\r\n"));

        // Internal whitespace is *not* trimmed and therefore counts toward length
        assertEquals("trimLength(\"a b c\") should be 5", 5, StringUtilities.trimLength("a b c"));
        assertEquals("trimLength(\" a b c \") should be 5", 5, StringUtilities.trimLength(" a b c "));

        // Verify behaviour with Unicode whitespace (e.g., non‑breaking space)
        String nbSpace = "\u00A0test\u00A0";
        // The standard trim() does not remove non‑breaking spaces, so length should include them
        assertEquals("trimLength(non‑breaking spaces) should be 6", 6, StringUtilities.trimLength(nbSpace));
    }
}
