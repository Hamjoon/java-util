package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SBTest {

    @Test
    public void testCount() {
        // Normal case: multiple occurrences
        String s1 = "abracadabra";
        // 'a' appears 5 times
        assertEquals(5, StringUtilities.count(s1, 'a'));

        // No occurrence
        String s2 = "hello world";
        assertEquals(0, StringUtilities.count(s2, 'z'));

        // Empty string should yield 0
        assertEquals(0, StringUtilities.count("", 'x'));

        // All characters are the same
        String s3 = "bbbbbb";
        assertEquals(6, StringUtilities.count(s3, 'b'));

        // Null string should be handled gracefully (returns 0)
        assertEquals(0, StringUtilities.count(null, 'n'));
    }
}
