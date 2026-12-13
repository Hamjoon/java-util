package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBuffer() {
        // ------------------------------------------------------------
        // 1. Verify conversion of a ByteBuffer does NOT use the Converter
        // ------------------------------------------------------------
        byte[] raw = new byte[]{10, 20, 30, 40};
        // The library method expects a ByteBuffer (or an Object that can be
        // cast to ByteBuffer).  Supplying a raw byte[] causes a ClassCastException,
        // so we wrap the array in a ByteBuffer before calling the method.
        ByteBuffer wrapped = ByteBuffer.wrap(raw);
        Converter mockConverter = mock(Converter.class);

        ByteBuffer fromArray = ByteBufferConversions.toByteBuffer(wrapped, mockConverter);
        assertNotNull("Resulting ByteBuffer should not be null", fromArray);
        // The method should simply return the supplied ByteBuffer instance.
        assertSame("The returned ByteBuffer should be the same instance that was supplied",
                wrapped, fromArray);
        assertEquals("ByteBuffer should have the same remaining bytes as the source array",
                raw.length, fromArray.remaining());

        // Verify content
        for (byte b : raw) {
            assertEquals(b, fromArray.get());
        }

        // Ensure the mock Converter was never invoked for a ByteBuffer input
        verify(mockConverter, never()).convert(any(), any());

        // ------------------------------------------------------------
        // 2. Verify conversion of an arbitrary object delegates to Converter
        // ------------------------------------------------------------
        class Dummy {}
        Dummy dummy = new Dummy();

        // Prepare a ByteBuffer that the mock will return
        ByteBuffer expected = ByteBuffer.allocate(8).putLong(0x1122334455667788L);
        expected.flip();

        // Configure mock behavior
        when(mockConverter.convert(dummy, ByteBuffer.class)).thenReturn(expected);

        ByteBuffer fromObject = ByteBufferConversions.toByteBuffer(dummy, mockConverter);
        assertSame("The ByteBuffer returned should be exactly the one supplied by the Converter",
                expected, fromObject);

        // Verify that the Converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(dummy, ByteBuffer.class);
    }
}
