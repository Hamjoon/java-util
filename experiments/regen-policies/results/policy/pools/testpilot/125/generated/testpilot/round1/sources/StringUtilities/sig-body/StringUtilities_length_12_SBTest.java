package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#length(CharSequence)}.
 */
public class StringUtilities_length_12_SBTest {

    @Test
    public void testLength() {
        // null should be treated as length 0
        assertEquals("null CharSequence should return 0", 0, StringUtilities.length(null));

        // empty CharSequence (String) should return 0
        assertEquals("empty String should return 0", 0, StringUtilities.length(""));

        // regular String
        assertEquals("String \"hello\" should return 5", 5, StringUtilities.length("hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("world");
        assertEquals("StringBuilder \"world\" should return 5", 5, StringUtilities.length(sb));

        // Mocked CharSequence to verify delegation
        CharSequence mockCs = Mockito.mock(CharSequence.class);
        Mockito.when(mockCs.length()).thenReturn(7);
        assertEquals("Mocked CharSequence should return the stubbed length 7", 7, StringUtilities.length(mockCs));

        // Verify that length() was indeed called on the mock
        Mockito.verify(mockCs).length();
    }
}
