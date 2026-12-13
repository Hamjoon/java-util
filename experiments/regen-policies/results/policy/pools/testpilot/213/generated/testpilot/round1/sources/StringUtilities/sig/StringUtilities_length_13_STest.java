package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_STest {

    @Test
    public void testLength() {
        // null input should be treated as length 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // empty string
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // simple ASCII string
        assertEquals("Length of \"hello\" should be 5", 5, StringUtilities.length("hello"));

        // string with spaces
        assertEquals("Length of \"a b c\" should be 5", 5, StringUtilities.length("a b c"));

        // Unicode character that is represented by a surrogate pair (length 2 in Java)
        assertEquals("Length of a single emoji should be 2", 2, StringUtilities.length("😀"));

        // Mixed ASCII and Unicode
        assertEquals("Length of \"ab😀cd\" should be 6", 6, StringUtilities.length("ab😀cd"));
    }
}
