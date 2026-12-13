package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBufferWithByteArrayThrowsClassCastException() {
        // The current implementation of ByteBufferConversions.toByteBuffer does NOT handle byte[]
        // arrays directly – it attempts to cast the source to ByteBuffer, resulting in a
        // ClassCastException. The test therefore verifies that this exception is thrown.
        byte[] sourceBytes = new byte[]{10, 20, 30, 40};

        try {
            ByteBufferConversions.toByteBuffer(sourceBytes, null);
            fail("Expected ClassCastException when passing a byte[] to ByteBufferConversions.toByteBuffer");
        } catch (ClassCastException e) {
            // expected – nothing to do
        }
    }

    @Test
    public void testToByteBufferWithExistingByteBufferReturnsSameInstance() {
        // 2. Pass an existing ByteBuffer – should return the same instance (identity)
        ByteBuffer original = ByteBuffer.allocate(8);
        original.putInt(0xDEADBEEF);
        original.flip();

        ByteBuffer fromBuffer = ByteBufferConversions.toByteBuffer(original, null);
        assertSame("When a ByteBuffer is supplied it should be returned unchanged", original, fromBuffer);
    }

    @Test
    public void testToByteBufferUsesProvidedConverterForUnsupportedTypes() {
        // 3. Supply an unsupported type (e.g., String) and verify that the provided Converter is used
        Converter mockConverter = mock(Converter.class);
        String payload = "hello world";
        ByteBuffer expected = ByteBuffer.wrap(payload.getBytes());

        when(mockConverter.convert(eq(payload), eq(ByteBuffer.class))).thenReturn(expected);

        ByteBuffer fromString = ByteBufferConversions.toByteBuffer(payload, mockConverter);
        assertSame("Converter's result should be returned directly", expected, fromString);
        verify(mockConverter, times(1)).convert(eq(payload), eq(ByteBuffer.class));
    }
}
