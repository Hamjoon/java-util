package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toByteArray_42_STest {

    @Test
    public void testToByteArray() {
        // ------------------------------------------------------------
        // 1. When the source object is already a byte[] the method must
        //    return the same instance and must NOT invoke the Converter.
        // ------------------------------------------------------------
        byte[] original = new byte[] {9, 8, 7};
        @SuppressWarnings("unchecked")
        Converter<byte[]> mockConverter = mock(Converter.class);

        byte[] resultFromByteArray = StringConversions.toByteArray(original, mockConverter);
        assertSame("Should return the original byte[] unchanged", original, resultFromByteArray);
        // No interaction with the mock because the value is already a byte[]
        verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. When the source object is NOT a byte[] the method must delegate
        //    to the supplied Converter and return whatever the Converter
        //    supplies.
        // ------------------------------------------------------------
        String source = "hello world";
        byte[] expected = new byte[] {1, 2, 3};

        // Configure the mock to return the expected byte[] for the given input
        when(mockConverter.convert(eq(source), eq(byte[].class))).thenReturn(expected);

        byte[] resultFromString = StringConversions.toByteArray(source, mockConverter);
        assertSame("Should return the byte[] supplied by the Converter", expected, resultFromString);

        // Verify that the Converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(source), eq(byte[].class));
    }
}
