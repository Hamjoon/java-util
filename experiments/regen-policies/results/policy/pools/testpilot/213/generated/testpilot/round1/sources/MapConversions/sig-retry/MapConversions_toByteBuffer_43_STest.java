package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer_fromByteArray() {
        // -----------------------------------------------------------------
        // 1) When the source is a byte[] it should be wrapped in a new
        //    ByteBuffer containing the same bytes.
        // -----------------------------------------------------------------
        Converter converter = mock(Converter.class);   // not used for this case

        byte[] byteArray = new byte[] { 10, 20, 30, 40 };
        ByteBuffer fromBytes = MapConversions.toByteBuffer(byteArray, converter);

        assertNotNull("Resulting ByteBuffer must not be null", fromBytes);
        assertEquals("ByteBuffer remaining must match source array length",
                byteArray.length, fromBytes.remaining());

        byte[] extracted = new byte[byteArray.length];
        fromBytes.get(extracted);
        assertArrayEquals("ByteBuffer must contain the same bytes as the source array",
                byteArray, extracted);
    }

    @Test
    public void testToByteBuffer_fromCustomObject() {
        // -----------------------------------------------------------------
        // 2) For an arbitrary object the Converter should be invoked to obtain
        //    a byte[] which is then wrapped in a ByteBuffer.
        // -----------------------------------------------------------------
        Converter converter = mock(Converter.class);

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

    @Test
    public void testToByteBuffer_fromMapContainingByteBuffer() {
        // -----------------------------------------------------------------
        // 3) When the source is a Map that already contains a ByteBuffer
        //    under a known key (e.g., "value"), the method should return that
        //    ByteBuffer unchanged.
        // -----------------------------------------------------------------
        Converter converter = mock(Converter.class);   // not used for this case

        ByteBuffer original = ByteBuffer.allocate(4);
        original.putInt(0xCAFEBABE);
        original.flip(); // prepare for reading

        // The MapConversions implementation expects a Map; we place the
        // ByteBuffer under the key "value" (the key used by the library).
        Map<String, Object> map = Collections.singletonMap("value", original);

        ByteBuffer result = MapConversions.toByteBuffer(map, converter);

        assertSame("ByteBuffer retrieved from map should be returned unchanged", original, result);
    }
}
