package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_3_SBDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null – should be true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null – should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Same content, same case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Same content, different case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "heLLo"));

        // Different content
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Different length
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));

        // Different CharSequence implementations (StringBuilder vs StringBuffer)
        StringBuilder sb = new StringBuilder("TeSt");
        StringBuffer sbuf = new StringBuffer("tEsT");
        assertTrue(StringUtilities.equalsIgnoreCase(sb, sbuf));

        // Mockito‑based CharSequence – equal ignoring case
        CharSequence mock1 = Mockito.mock(CharSequence.class);
        CharSequence mock2 = Mockito.mock(CharSequence.class);
        Mockito.when(mock1.length()).thenReturn(3);
        Mockito.when(mock2.length()).thenReturn(3);
        Mockito.when(mock1.charAt(0)).thenReturn('a');
        Mockito.when(mock1.charAt(1)).thenReturn('B');
        Mockito.when(mock1.charAt(2)).thenReturn('c');
        Mockito.when(mock2.charAt(0)).thenReturn('A');
        Mockito.when(mock2.charAt(1)).thenReturn('b');
        Mockito.when(mock2.charAt(2)).thenReturn('C');
        assertTrue(StringUtilities.equalsIgnoreCase(mock1, mock2));

        // Mockito‑based CharSequence – not equal (case‑insensitive mismatch)
        Mockito.when(mock2.charAt(1)).thenReturn('x'); // change one character
        assertFalse(StringUtilities.equalsIgnoreCase(mock1, mock2));
    }
}
