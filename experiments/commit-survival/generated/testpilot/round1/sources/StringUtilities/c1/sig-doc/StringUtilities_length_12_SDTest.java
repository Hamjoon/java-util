package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#length(CharSequence)}.
 */
public class StringUtilities_length_12_SDTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals("null should yield 0", 0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals("empty string should yield 0", 0, StringUtilities.length(""));

        // regular String
        assertEquals("Hello should have length 5", 5, StringUtilities.length("Hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("World");
        assertEquals("StringBuilder 'World' should have length 5", 5, StringUtilities.length(sb));

        // Mocked CharSequence using Mockito
        CharSequence mockSeq = Mockito.mock(CharSequence.class);
        Mockito.when(mockSeq.length()).thenReturn(7);
        assertEquals("Mocked CharSequence should return the stubbed length 7", 7, StringUtilities.length(mockSeq));
    }
}
