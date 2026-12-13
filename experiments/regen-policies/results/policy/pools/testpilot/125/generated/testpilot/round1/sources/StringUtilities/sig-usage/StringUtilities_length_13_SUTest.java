package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SUTest {

    @Test
    public void testLength() {
        // Null input should be treated as empty and return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty string should return 0
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Regular ASCII string
        assertEquals("Length of \"hello\" should be 5", 5, StringUtilities.length("hello"));

        // String with spaces and punctuation
        assertEquals("Length of \" a b c! \" should be 8", 8, StringUtilities.length(" a b c! "));

        // String containing Unicode characters (surrogate pairs count as two char units)
        // The musical symbol G clef (U+1D11E) is represented by a surrogate pair.
        String musicalSymbol = "\uD834\uDD1E"; // length() should be 2
        assertEquals("Length of a single Unicode surrogate pair should be 2", 2, StringUtilities.length(musicalSymbol));

        // Mixed string with ASCII and Unicode surrogate pair
        String mixed = "A" + musicalSymbol + "Z"; // "A𝄞Z" -> length 4
        assertEquals("Length of mixed string should be 4", 4, StringUtilities.length(mixed));
    }
}
