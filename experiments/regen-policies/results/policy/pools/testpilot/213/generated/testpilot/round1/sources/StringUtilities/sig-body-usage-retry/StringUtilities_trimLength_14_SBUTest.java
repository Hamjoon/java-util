package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBUTest {

    @Test
    public void testTrimLength() {
        // null input should be treated as empty
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string and whitespace‑only strings should have length 0 after trim
        assertEquals(0, StringUtilities.trimLength(""));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength("\t\n\r"));

        // strings with leading and/or trailing whitespace should have the length of the trimmed content
        assertEquals(3, StringUtilities.trimLength(" abc"));
        assertEquals(3, StringUtilities.trimLength("abc "));
        assertEquals(3, StringUtilities.trimLength(" abc "));

        // internal whitespace is preserved, so it contributes to the length
        assertEquals(5, StringUtilities.trimLength(" a b c "));
        // after trimming leading tab and trailing newline (and the space before the newline),
        // the remaining string is "Hello" which has length 5
        assertEquals(5, StringUtilities.trimLength("\tHello \n"));
    }
}
