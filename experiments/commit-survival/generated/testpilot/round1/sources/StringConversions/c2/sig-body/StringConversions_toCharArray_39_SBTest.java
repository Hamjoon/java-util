package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharArray(Object, Converter)}.
 */
public class StringConversions_toCharArray_39_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – non‑empty String
        char[] hello = StringConversions.toCharArray("hello", mockConverter);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, hello);

        // Act & Assert – empty String should yield a zero‑length array
        char[] empty = StringConversions.toCharArray("", mockConverter);
        assertEquals(0, empty.length);

        // Act & Assert – an object whose toString() returns a non‑empty value
        Object sb = new StringBuilder("abc");
        char[] abc = StringConversions.toCharArray(sb, mockConverter);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, abc);

        // Verify that the Converter was never consulted
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
