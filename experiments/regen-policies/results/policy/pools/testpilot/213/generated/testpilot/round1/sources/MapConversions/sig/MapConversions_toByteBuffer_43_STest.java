package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer() {
        // Mock a Converter for the custom object case
        Converter converter = mock(Converter.class);

        // -----------------------------------------------------------------
        // 1) When the source is already a ByteBuffer it should be returned
        //    unchanged (same instance).
        // -----------------------------------------------------------------
        ByteBuffer original = ByteBuffer.allocate(4);
        original.putInt(0xCAFEBABE);
        original.flip(); // prepare for reading
        ByteBuffer fromBuffer = MapConversions.toByteBuffer(original, converter);
        assertSame("ByteBuffer should be returned unchanged", original, fromBuffer);

        // -----------------------------------------------------------------
        // 2) When the source is a byte[] it should be wrapped in a new
        //    ByteBuffer containing the same bytes.
        // -----------------------------------------------------------------
        byte[] byteArray = new byte[] { 10, 20, 30, 40 };
        ByteBuffer fromBytes = MapConversions.toByteBuffer(byteArray, converter);
        assertNotNull("Resulting ByteBuffer must not be null", fromBytes);
        assertEquals("ByteBuffer capacity must match source array length",
                byteArray.length, fromBytes.remaining());
        byte[] extracted = new byte[byteArray.length];
        fromBytes.get(extracted);
        assertArrayEquals("ByteBuffer must contain the same bytes as the source array",
                byteArray, extracted);

        // -----------------------------------------------------------------
        // 3) For an arbitrary object the Converter should be invoked to obtain
        //    a byte[] which is then wrapped in a ByteBuffer.
        // -----------------------------------------------------------------
        Object customObj = new Object();
        byte[] customBytes = new byte[] { 5, 6, 7, 8, 9 };
        when(converter.convert(customObj, byte[].class)).thenReturn(customBytes);

        ByteBuffer fromCustom = MapConversions.toByteBuffer(customObj, converter);
        assertNotNull("Resulting ByteBuffer for custom object must not be null", fromCustom);
        assertEquals("ByteBuffer must have the same length as the bytes returned by the converter",
                customBytes.length, fromCustom.remaining());

        byte[] extractedCustom = new byte[customBytes.length];
        fromCustom.get(extractedCustom);
        assertArrayEquals("ByteBuffer must contain the bytes supplied by the converter",
                customBytes, extractedCustom);

        // Verify that the converter was called exactly once with the expected arguments
        verify(converter, times(1)).convert(customObj, byte[].class);
    }
}
