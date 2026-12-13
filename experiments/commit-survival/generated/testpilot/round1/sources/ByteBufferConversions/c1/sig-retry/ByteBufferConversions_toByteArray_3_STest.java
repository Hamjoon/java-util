package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ByteBufferConversions_toByteArray_3_STest {

    @Test
    public void testToByteArray() {
        // ----- 1. Verify conversion via a supplied Converter for a non‑ByteBuffer object -----
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] expectedFromString = "hello".getBytes(StandardCharsets.UTF_8);
        // When the converter is asked to convert a String to a byte[], return the expected bytes.
        Mockito.when(mockConverter.convert("hello", byte[].class)).thenReturn(expectedFromString);

        byte[] actualFromString = ByteBufferConversions.toByteArray("hello", mockConverter);
        assertArrayEquals(
                "Converter should produce the expected byte array for a String input",
                expectedFromString, actualFromString);

        // ----- 2. Verify direct handling of a ByteBuffer (no conversion via the Converter) -----
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{9, 8, 7});
        byte[] actualFromBuffer = ByteBufferConversions.toByteArray(buffer, mockConverter);
        assertArrayEquals(
                "ByteBuffer should be converted to its backing byte array directly",
                new byte[]{9, 8, 7}, actualFromBuffer);

        // ----- 3. Ensure the Converter was only invoked for the String case -----
        // The mock should have been called exactly once (the String conversion) and never for the ByteBuffer.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert("hello", byte[].class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
