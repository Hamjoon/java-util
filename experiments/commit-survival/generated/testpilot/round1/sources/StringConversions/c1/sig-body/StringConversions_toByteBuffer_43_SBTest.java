package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toByteBuffer(Object, Converter)}.
 */
public class StringConversions_toByteBuffer_43_SBTest {

    @Test
    public void testToByteBuffer() {
        // -----------------------------------------------------------------
        // Scenario 1 – the source object is a String (or any object) and the
        // Converter is mocked to return a known byte[].
        // -----------------------------------------------------------------
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion contract used by StringConversions is: convert(Object, byte[].class)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(byte[].class)))
               .thenReturn(expectedBytes);

        ByteBuffer buffer = StringConversions.toByteBuffer("any string", mockConverter);
        assertNotNull("ByteBuffer must not be null", buffer);
        // The buffer should wrap the exact array returned by the mock.
        assertArrayEquals("Buffer content must match the expected byte array", expectedBytes, buffer.array());
        // Position should be at the start and limit should equal the array length.
        assertEquals("Position should be 0", 0, buffer.position());
        assertEquals("Limit should equal the length of the byte array", expectedBytes.length, buffer.limit());

        // -----------------------------------------------------------------
        // Scenario 2 – the source object is already a byte[].
        // The mock is set up to return the same array it receives.
        // -----------------------------------------------------------------
        byte[] sourceArray = new byte[] { (byte)0xAA, (byte)0xBB };
        Mockito.when(mockConverter.convert(sourceArray, byte[].class)).thenReturn(sourceArray);

        ByteBuffer bufferFromArray = StringConversions.toByteBuffer(sourceArray, mockConverter);
        assertNotNull("ByteBuffer from byte[] must not be null", bufferFromArray);
        assertArrayEquals("Buffer must wrap the original byte[]", sourceArray, bufferFromArray.array());

        // -----------------------------------------------------------------
        // Scenario 3 – the source object is null.
        // The mock returns an empty byte[] for a null input.
        // -----------------------------------------------------------------
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(byte[].class)))
               .thenReturn(new byte[0]);

        ByteBuffer emptyBuffer = StringConversions.toByteBuffer(null, mockConverter);
        assertNotNull("ByteBuffer for null input must not be null", emptyBuffer);
        assertEquals("Empty buffer should have zero remaining bytes", 0, emptyBuffer.remaining());
        assertEquals("Empty buffer limit should be zero", 0, emptyBuffer.limit());
    }
}
