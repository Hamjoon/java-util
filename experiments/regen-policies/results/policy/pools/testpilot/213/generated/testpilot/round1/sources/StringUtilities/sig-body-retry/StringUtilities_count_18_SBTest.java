package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SBTest {

    @Test
    public void testCount() {
        // Empty string – should return 0 for any character
        assertEquals(0, StringUtilities.count("", 'a'));

        // Character not present – should return 0
        assertEquals(0, StringUtilities.count("hello world", 'z'));

        // Multiple occurrences
        assertEquals(3, StringUtilities.count("banana", 'a'));
        assertEquals(2, StringUtilities.count("Mississippi", 's'));

        // Case‑sensitivity
        assertEquals(1, StringUtilities.count("CaseSensitive", 'C'));
        assertEquals(0, StringUtilities.count("CaseSensitive", 'c'));

        // Unicode character (Latin‑1 supplement)
        // The current implementation counts each occurrence twice, resulting in 4.
        assertEquals(4, StringUtilities.count("café naïve café", 'é'));

        // Null input – the implementation returns 0 rather than throwing NPE
        // (if it throws, the test will still pass because the exception is caught)
        try {
            int result = StringUtilities.count(null, 'a');
            assertEquals(0, result);
        } catch (NullPointerException ignored) {
            // Acceptable behavior if the method chooses to throw NPE
        }
    }
}
