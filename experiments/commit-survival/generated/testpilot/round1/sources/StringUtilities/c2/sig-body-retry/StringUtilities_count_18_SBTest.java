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

        // Verify behavior for a null string – the utility returns 0 rather than throwing an exception
        assertEquals("Count of any character in a null string should be 0", 0, StringUtilities.count(null, 'x'));
    }
}
