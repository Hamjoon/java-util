package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toStringBuffer_6_STest {

    @Test
    public void testToStringBuffer() {
        // -----------------------------------------------------------------
        // 1) When the source object is a CharSequence (String), the method
        //    should return a StringBuffer containing the same characters and
        //    must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        Converter<String> stringConverter = Mockito.mock(Converter.class);
        String sourceString = "Hello, World!";
        StringBuffer sbFromString = ByteBufferConversions.toStringBuffer(sourceString, stringConverter);
        assertNotNull("Resulting StringBuffer must not be null", sbFromString);
        assertEquals("String content must be preserved", sourceString, sbFromString.toString());
        // No interaction with the converter for a CharSequence source.
        Mockito.verifyZeroInteractions(stringConverter);

        // -----------------------------------------------------------------
        // 2) When the source object is a byte[] the method should delegate to
        //    the Converter to obtain a String representation, then wrap it in
        //    a StringBuffer.  The mock converter is programmed to return a
        //    known string so we can assert the final buffer content.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = (Converter<Object>) Mockito.mock(Converter.class);
        byte[] sourceBytes = new byte[] { 0x41, 0x42, 0x43 }; // "ABC" in ASCII
        Mockito.when(mockConverter.convert(sourceBytes, String.class)).thenReturn("ABC");

        StringBuffer sbFromBytes = ByteBufferConversions.toStringBuffer(sourceBytes, mockConverter);
        assertNotNull("Resulting StringBuffer must not be null for byte[] input", sbFromBytes);
        assertEquals("Converted content must match the mock converter output", "ABC", sbFromBytes.toString());

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceBytes, String.class);
        // No further interactions.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
