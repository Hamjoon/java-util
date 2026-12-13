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
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Regular CharSequence (String) should return its length
        String hello = "hello";
        assertEquals("Length of a non‑null CharSequence should match its length",
                     hello.length(),
                     StringUtilities.length(hello));

        // Verify that a CharSequence implementation is consulted exactly once
        CharSequence mockSeq = Mockito.mock(CharSequence.class);
        Mockito.when(mockSeq.length()).thenReturn(7);
        int length = StringUtilities.length(mockSeq);
        assertEquals("Length returned from mock should be the stubbed value", 7, length);
        Mockito.verify(mockSeq, Mockito.times(1)).length();
    }
}
