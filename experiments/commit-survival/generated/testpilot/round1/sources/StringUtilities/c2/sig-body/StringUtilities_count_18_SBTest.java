package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_18_SBTest {

    @Test
    public void testCount() {
        // Basic cases
        assertEquals("Count of 'l' in \"hello\" should be 2", 2, StringUtilities.count("hello", 'l'));
        assertEquals("Count of 'a' in empty string should be 0", 0, StringUtilities.count("", 'a'));
        assertEquals("Count of 'a' in \"aaaa\" should be 4", 4, StringUtilities.count("aaaa", 'a'));
        assertEquals("Count of 'd' in \"abc\" should be 0", 0, StringUtilities.count("abc", 'd'));

        // Unicode character (Latin‑1 supplement)
        assertEquals("Count of 'é' in \"caféé\" should be 2", 2, StringUtilities.count("caféé", 'é'));

        // Verify that a NullPointerException is thrown for a null string
        try {
            StringUtilities.count(null, 'x');
            fail("Expected NullPointerException when counting characters in a null string");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
