package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toByteBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a mock Converter (not used for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should throw NullPointerException (current implementation behavior)
        assertThrows("Converting null should throw NPE", NullPointerException.class,
                () -> ByteBufferConversions.toByteBuffer(null, mockConverter));

        // 2. Converting a byte[] should produce a ByteBuffer with identical content
        byte[] sourceBytes = new byte[] {10, 20, 30, 40};
        ByteBuffer bufferFromArray = ByteBufferConversions.toByteBuffer(sourceBytes, mockConverter);
        assertNotNull("ByteBuffer result must not be null", bufferFromArray);
        assertEquals("ByteBuffer length must match source array length",
                sourceBytes.length, bufferFromArray.remaining());

        byte[] extracted = new byte[sourceBytes.length];
        bufferFromArray.get(extracted);
        assertArrayEquals("ByteBuffer content must equal the original byte array",
                sourceBytes, extracted);

        // 3. Passing an existing ByteBuffer should return the same instance
        ByteBuffer originalBuffer = ByteBuffer.wrap(new byte[] {5, 6, 7});
        ByteBuffer returnedBuffer = ByteBufferConversions.toByteBuffer(originalBuffer, mockConverter);
        assertSame("When a ByteBuffer is supplied, the same instance should be returned",
                originalBuffer, returnedBuffer);
    }
}
