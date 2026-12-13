package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toStringBuffer_6_STest {

    @Test
    public void testToStringBuffer() {
        // ------------------------------------------------------------
        // 1) When the source object is already a CharSequence (String),
        //    the method should return a StringBuffer containing the same
        //    characters and must NOT invoke the supplied Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String sourceString = "already a string";

        StringBuffer resultFromString = ByteBufferConversions.toStringBuffer(sourceString, mockConverter);
        assertNotNull("Result must not be null", resultFromString);
        assertEquals("String content should be unchanged", sourceString, resultFromString.toString());

        // Verify that the converter was never used for a CharSequence input.
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) When the source object is a byte[] the method should delegate
        //    to the Converter to obtain a String representation, then wrap
        //    that String in a StringBuffer.
        // ------------------------------------------------------------
        byte[] sourceBytes = "byte array".getBytes(StandardCharsets.UTF_8);
        String convertedString = "converted from bytes";

        // Configure the mock to return the expected String when asked to convert
        // the byte[] to a String.
        Mockito.when(mockConverter.convert(sourceBytes, String.class)).thenReturn(convertedString);

        StringBuffer resultFromBytes = ByteBufferConversions.toStringBuffer(sourceBytes, mockConverter);
        assertNotNull("Result must not be null for byte[] input", resultFromBytes);
        assertEquals("Resulting StringBuffer should contain the converted string",
                     convertedString, resultFromBytes.toString());

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceBytes, String.class);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
