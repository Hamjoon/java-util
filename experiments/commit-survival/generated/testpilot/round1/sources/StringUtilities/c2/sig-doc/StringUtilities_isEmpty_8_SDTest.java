package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_8_SDTest {

    @Test
    public void testIsEmpty() {
        // null and empty strings are considered empty
        assertTrue(StringUtilities.isEmpty(null));
        assertTrue(StringUtilities.isEmpty(""));
        // whitespace only strings are considered empty
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));
        // non‑empty strings are not empty
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        // other CharSequence implementations
        assertTrue(StringUtilities.isEmpty(new StringBuilder()));
        assertFalse(StringUtilities.isEmpty(new StringBuilder("test")));
        // mock a CharSequence that contains only whitespace
        CharSequence mock = Mockito.mock(CharSequence.class);
        Mockito.when(mock.length()).thenReturn(3);
        Mockito.when(mock.charAt(0)).thenReturn(' ');
        Mockito.when(mock.charAt(1)).thenReturn('\t');
        Mockito.when(mock.charAt(2)).thenReturn('\n');
        assertTrue(StringUtilities.isEmpty(mock));
    }
}
