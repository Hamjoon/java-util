package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SDTest {

    @Test
    public void testEquals() {
        // Both null → true
        assertTrue(StringUtilities.equals(null, null));

        // One null, one non‑null → false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // Identical strings → true
        assertTrue(StringUtilities.equals("test", "test"));

        // Different case → false (case‑sensitive)
        assertFalse(StringUtilities.equals("test", "Test"));

        // Different length → false
        assertFalse(StringUtilities.equals("test", "testing"));

        // Different CharSequence implementations but same content → true
        StringBuilder sb1 = new StringBuilder("hello");
        StringBuilder sb2 = new StringBuilder("hello");
        assertTrue(StringUtilities.equals(sb1, sb2));

        // Mixed implementations (String vs StringBuffer) → true
        assertTrue(StringUtilities.equals("world", new StringBuffer("world")));

        // Mock CharSequence that matches the string "abc" → true
        CharSequence mockEqual = Mockito.mock(CharSequence.class);
        Mockito.when(mockEqual.length()).thenReturn(3);
        Mockito.when(mockEqual.charAt(0)).thenReturn('a');
        Mockito.when(mockEqual.charAt(1)).thenReturn('b');
        Mockito.when(mockEqual.charAt(2)).thenReturn('c');
        assertTrue(StringUtilities.equals("abc", mockEqual));

        // Mock CharSequence that differs at the last character → false
        CharSequence mockDiff = Mockito.mock(CharSequence.class);
        Mockito.when(mockDiff.length()).thenReturn(3);
        Mockito.when(mockDiff.charAt(0)).thenReturn('a');
        Mockito.when(mockDiff.charAt(1)).thenReturn('b');
        Mockito.when(mockDiff.charAt(2)).thenReturn('d');
        assertFalse(StringUtilities.equals("abc", mockDiff));
    }
}
