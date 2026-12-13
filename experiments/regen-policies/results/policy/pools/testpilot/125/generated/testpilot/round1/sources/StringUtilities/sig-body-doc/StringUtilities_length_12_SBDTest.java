package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_12_SBDTest {

    @Test
    public void testLength() {
        // Null CharSequence should yield 0
        assertEquals("Null CharSequence should return 0", 0, StringUtilities.length(null));

        // Regular CharSequence should return its length
        CharSequence hello = "hello";
        assertEquals("String \"hello\" should have length 5", 5, StringUtilities.length(hello));

        // Verify that the method delegates to CharSequence.length() exactly once
        CharSequence mockSeq = Mockito.mock(CharSequence.class);
        Mockito.when(mockSeq.length()).thenReturn(7);
        int length = StringUtilities.length(mockSeq);
        assertEquals("Mocked CharSequence should return the stubbed length 7", 7, length);
        Mockito.verify(mockSeq, Mockito.times(1)).length();
    }
}
