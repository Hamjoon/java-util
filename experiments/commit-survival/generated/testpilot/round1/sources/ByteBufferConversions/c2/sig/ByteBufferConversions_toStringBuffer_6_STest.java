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
        // -------------------------------------------------
        // 1. Convert a simple String – the converter should be invoked
        //    and the returned StringBuffer must contain the same text.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String inputString = "hello world";

        // Stub the converter to return a new StringBuffer with the same content.
        Mockito.when(mockConverter.convert(inputString, StringBuffer.class))
               .thenReturn(new StringBuffer(inputString));

        StringBuffer sbFromString = ByteBufferConversions.toStringBuffer(inputString, mockConverter);
        assertNotNull("Resulting StringBuffer must not be null", sbFromString);
        assertEquals("Converted StringBuffer must contain the original text",
                     inputString, sbFromString.toString());

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(inputString, StringBuffer.class);

        // -------------------------------------------------
        // 2. Convert a byte[] – the converter should be used and the
        //    exact StringBuffer instance returned by the mock must be
        //    propagated back to the caller.
        // -------------------------------------------------
        byte[] inputBytes = new byte[] { 'a', 'b', 'c' };
        StringBuffer expectedBuffer = new StringBuffer("abc");

        // Stub the converter for the byte[] case.
        Mockito.when(mockConverter.convert(inputBytes, StringBuffer.class))
               .thenReturn(expectedBuffer);

        StringBuffer sbFromBytes = ByteBufferConversions.toStringBuffer(inputBytes, mockConverter);
        assertSame("The StringBuffer returned by the converter must be returned unchanged",
                   expectedBuffer, sbFromBytes);

        // Verify that the converter was called for the byte[] conversion as well.
        Mockito.verify(mockConverter).convert(inputBytes, StringBuffer.class);
    }
}
