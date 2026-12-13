package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_12_SDTest {

    @Test
    public void testLength() {
        // null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // empty CharSequence should return 0
        assertEquals(0, StringUtilities.length(""));

        // regular String
        assertEquals(5, StringUtilities.length("Hello"));

        // StringBuilder (implements CharSequence)
        assertEquals(3, StringUtilities.length(new StringBuilder("abc")));

        // Mocked CharSequence to ensure the method delegates to cs.length()
        CharSequence mockCs = Mockito.mock(CharSequence.class);
        Mockito.when(mockCs.length()).thenReturn(7);
        assertEquals(7, StringUtilities.length(mockCs));
        // Verify that length() was invoked exactly once
        Mockito.verify(mockCs, Mockito.times(1)).length();
    }
}
