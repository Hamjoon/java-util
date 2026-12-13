package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_lastIndexOf_15_SUTest {

    @Test
    public void testLastIndexOf() {
        // Simple case – character present once
        assertEquals("lastIndexOf(\"abcde\", 'c') should be 2",
                2, StringUtilities.lastIndexOf("abcde", 'c'));

        // Multiple occurrences – should return the last one
        assertEquals("lastIndexOf(\"abcabc\", 'a') should be 3",
                3, StringUtilities.lastIndexOf("abcabc", 'a'));

        // Character not present – should return -1
        assertEquals("lastIndexOf(\"abc\", 'z') should be -1",
                -1, StringUtilities.lastIndexOf("abc", 'z'));

        // Empty string – any character yields -1
        assertEquals("lastIndexOf(\"\", 'a') should be -1",
                -1, StringUtilities.lastIndexOf("", 'a'));

        // Null string – utility is expected to treat it as empty and return -1
        assertEquals("lastIndexOf(null, 'a') should be -1",
                -1, StringUtilities.lastIndexOf(null, 'a'));

        // Path‑like string – verify correct handling of repeated delimiter
        assertEquals("lastIndexOf(\"/a/b/c/\", '/') should be 6",
                6, StringUtilities.lastIndexOf("/a/b/c/", '/'));

        // Unicode character – ensure method works with non‑ASCII chars
        assertEquals("lastIndexOf(\"αβγδα\", 'δ') should be 3",
                3, StringUtilities.lastIndexOf("αβγδα", 'δ'));

        // Character at the very end
        assertEquals("lastIndexOf(\"test!\", '!') should be 4",
                4, StringUtilities.lastIndexOf("test!", '!'));

        // Character at the very beginning
        assertEquals("lastIndexOf(\"!test\", '!') should be 0",
                0, StringUtilities.lastIndexOf("!test", '!'));
    }
}
