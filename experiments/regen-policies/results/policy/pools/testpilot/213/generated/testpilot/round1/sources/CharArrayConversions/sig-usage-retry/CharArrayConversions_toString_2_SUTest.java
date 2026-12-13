package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 */
public class CharArrayConversions_toString_2_SUTest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter that simply returns a fixed string for any non‑char[] input.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted");

        // Act & Assert 1: When the source object is a char[] the method should return a new String
        // with the same characters and must NOT invoke the Converter.
        char[] chars = new char[] { 'J', 'u', 'n', 'i', 't' };
        String resultFromCharArray = CharArrayConversions.toString(chars, mockConverter);
        assertEquals("JUnit", resultFromCharArray);
        // Verify that the converter was never called for the char[] case.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(String.class));

        // Act & Assert 2: When the source object is NOT a char[] the method should delegate
        // to the provided Converter.
        Integer nonCharInput = 42;
        String resultFromNonChar = CharArrayConversions.toString(nonCharInput, mockConverter);
        assertEquals("converted", resultFromNonChar);
        // Verify that the converter was called exactly once with the non‑char[] input.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(nonCharInput, String.class);
    }
}
