package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SDTest {

    @Test
    public void testTrimLength() {
        // null input should yield 0
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string and whitespace‑only strings should also yield 0
        assertEquals(0, StringUtilities.trimLength(""));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength("\t\n\r"));

        // strings without surrounding whitespace retain their length
        assertEquals(5, StringUtilities.trimLength("hello"));
        assertEquals(11, StringUtilities.trimLength("Hello World"));

        // leading and/or trailing whitespace is ignored
        assertEquals(5, StringUtilities.trimLength("  hello  "));
        assertEquals(11, StringUtilities.trimLength("\tHello World\n"));
        assertEquals(11, StringUtilities.trimLength("  Hello World  "));
    }
}
