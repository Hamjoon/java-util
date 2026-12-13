package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_3_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null, one non‑null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // same content, same case → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // same content, different case → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo WoRLd", "hEllo wOrLD"));

        // different CharSequence implementations
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("World"), "world"));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder("TeStInG"), new StringBuffer("testing")));

        // different content → false
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ab"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "ABCd"));

        // Unicode simple case‑insensitive check (Latin‑1)
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
        assertFalse(StringUtilities.equalsIgnoreCase("café", "CAFE")); // missing accent

        // Mocked CharSequence – equal ignoring case
        CharSequence mockUpper = Mockito.mock(CharSequence.class);
        CharSequence mockLower = Mockito.mock(CharSequence.class);
        Mockito.when(mockUpper.length()).thenReturn(3);
        Mockito.when(mockLower.length()).thenReturn(3);
        Mockito.when(mockUpper.charAt(0)).thenReturn('A');
        Mockito.when(mockUpper.charAt(1)).thenReturn('b');
        Mockito.when(mockUpper.charAt(2)).thenReturn('C');
        Mockito.when(mockLower.charAt(0)).thenReturn('a');
        Mockito.when(mockLower.charAt(1)).thenReturn('B');
        Mockito.when(mockLower.charAt(2)).thenReturn('c');
        assertTrue(StringUtilities.equalsIgnoreCase(mockUpper, mockLower));

        // Mocked CharSequence – different length
        CharSequence mockDiffLen = Mockito.mock(CharSequence.class);
        Mockito.when(mockDiffLen.length()).thenReturn(2);
        Mockito.when(mockDiffLen.charAt(Mockito.anyInt())).thenReturn('x');
        assertFalse(StringUtilities.equalsIgnoreCase(mockUpper, mockDiffLen));
    }
}
