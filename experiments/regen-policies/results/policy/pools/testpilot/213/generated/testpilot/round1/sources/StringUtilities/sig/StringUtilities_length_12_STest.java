package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringUtilities_length_12_STest {

    @Test
    public void testLength() {
        // null should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // empty CharSequence
        assertEquals(0, StringUtilities.length(""));

        // regular String
        assertEquals(5, StringUtilities.length("hello"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("world");
        assertEquals(5, StringUtilities.length(sb));

        // Mocked CharSequence with a predefined length
        CharSequence mockCs = Mockito.mock(CharSequence.class);
        Mockito.when(mockCs.length()).thenReturn(7);
        assertEquals(7, StringUtilities.length(mockCs));

        // Unicode surrogate pair (emoji) – length counts UTF‑16 code units
        String emoji = "😀"; // U+1F600, represented by two char units
        assertEquals(2, StringUtilities.length(emoji));
    }
}
