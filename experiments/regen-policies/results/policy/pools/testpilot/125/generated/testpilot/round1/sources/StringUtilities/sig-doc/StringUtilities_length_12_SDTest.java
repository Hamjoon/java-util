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
        // null should return 0
        assertEquals(0, StringUtilities.length(null));

        // empty CharSequence should return 0
        assertEquals(0, StringUtilities.length(""));

        // regular String
        assertEquals(4, StringUtilities.length("test"));

        // StringBuilder (implements CharSequence)
        assertEquals(3, StringUtilities.length(new StringBuilder("abc")));

        // Mocked CharSequence using Mockito
        CharSequence mockSeq = Mockito.mock(CharSequence.class);
        Mockito.when(mockSeq.length()).thenReturn(7);
        assertEquals(7, StringUtilities.length(mockSeq));
    }
}
