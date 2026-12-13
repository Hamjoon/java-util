package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimLength_14_SBDUTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string should return 0
        assertEquals(0, StringUtilities.trimLength(""));

        // string containing only whitespace should return 0
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength("\t\n\r"));

        // string with leading and trailing whitespace should return trimmed length
        assertEquals(5, StringUtilities.trimLength("  hello  "));
        assertEquals(3, StringUtilities.trimLength("\tabc\n"));
        assertEquals(4, StringUtilities.trimLength("  test"));

        // string with no surrounding whitespace should return its length
        assertEquals(7, StringUtilities.trimLength("goodbye"));
    }
}
