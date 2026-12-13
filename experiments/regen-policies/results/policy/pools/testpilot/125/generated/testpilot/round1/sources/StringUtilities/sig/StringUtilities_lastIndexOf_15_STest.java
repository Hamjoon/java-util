package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_lastIndexOf_15_STest {

    @Test
    public void testLastIndexOf() {
        // Typical case with several occurrences
        assertEquals(7, StringUtilities.lastIndexOf("abc/def/ghi", '/'));

        // Character not present
        assertEquals(-1, StringUtilities.lastIndexOf("abcdef", '/'));

        // Empty string
        assertEquals(-1, StringUtilities.lastIndexOf("", '/'));

        // Character at the very beginning
        assertEquals(0, StringUtilities.lastIndexOf("/abc", '/'));

        // Character at the very end
        assertEquals(3, StringUtilities.lastIndexOf("abc/", '/'));

        // Multiple identical characters – ensure the last one is returned
        assertEquals(5, StringUtilities.lastIndexOf("a:b:c:d:e:f", ':'));

        // Unicode character handling
        assertEquals(2, StringUtilities.lastIndexOf("abécdé", 'é'));

        // Null input should result in a NullPointerException
        try {
            StringUtilities.lastIndexOf(null, '/');
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
