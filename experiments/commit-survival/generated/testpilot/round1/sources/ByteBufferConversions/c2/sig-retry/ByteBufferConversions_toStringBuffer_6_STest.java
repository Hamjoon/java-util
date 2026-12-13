package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests for {@link ByteBufferConversions#toStringBuffer(Object, Converter)}.
 *
 * The original test passed a {@link String} (and a {@code byte[]}) directly to the method,
 * which caused a {@code ClassCastException} because {@code ByteBufferConversions.toStringBuffer}
 * expects the source object to be a {@link ByteBuffer}.  This fixed version supplies a
 * {@code ByteBuffer} that wraps the underlying data, allowing the mock {@link Converter}
 * to be exercised correctly.
 */
public class ByteBufferConversions_toStringBuffer_6_STest {

    @Test
    public void testToStringBuffer_WithStringWrappedInByteBuffer() {
        // -------------------------------------------------
        // 1. Convert a simple String wrapped in a ByteBuffer – the converter should be invoked
        //    and the returned StringBuffer must contain the same text.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String original = "hello world";

        // Create a ByteBuffer that contains the UTF‑8 bytes of the string.
        ByteBuffer stringBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        // Stub the converter to return a new StringBuffer with the same content.
        Mockito.when(mockConverter.convert(stringBuffer, StringBuffer.class))
               .thenReturn(new StringBuffer(original));

        StringBuffer sbFromString = ByteBufferConversions.toStringBuffer(stringBuffer, mockConverter);
        assertNotNull("Resulting StringBuffer must not be null", sbFromString);
        assertEquals("Converted StringBuffer must contain the original text",
                     original, sbFromString.toString());

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(stringBuffer, StringBuffer.class);
    }

    @Test
    public void testToStringBuffer_WithByteArrayWrappedInByteBuffer() {
        // -------------------------------------------------
        // 2. Convert a byte[] wrapped in a ByteBuffer – the converter should be used and the
        //    exact StringBuffer instance returned by the mock must be propagated back to the caller.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] bytes = new byte[] { 'a', 'b', 'c' };
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        StringBuffer expectedBuffer = new StringBuffer("abc");

        // Stub the converter for the byte[] case (now wrapped in a ByteBuffer).
        Mockito.when(mockConverter.convert(byteBuffer, StringBuffer.class))
               .thenReturn(expectedBuffer);

        StringBuffer sbFromBytes = ByteBufferConversions.toStringBuffer(byteBuffer, mockConverter);
        assertSame("The StringBuffer returned by the converter must be returned unchanged",
                   expectedBuffer, sbFromBytes);

        // Verify that the converter was called for the byte[] conversion as well.
        Mockito.verify(mockConverter).convert(byteBuffer, StringBuffer.class);
    }
}
