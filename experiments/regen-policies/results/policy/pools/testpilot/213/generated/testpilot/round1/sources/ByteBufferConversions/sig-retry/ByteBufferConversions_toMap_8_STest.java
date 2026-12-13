package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteBufferConversions_toMap_8_STest {

    @Test
    public void testToMap() {
        // Arrange – a ByteBuffer containing a known sequence of bytes
        byte[] data = new byte[] { 10, 20, 30, 40 };
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // Ensure the buffer is positioned at the start (the method works on the remaining bytes)
        buffer.position(0);

        // The Converter used by the library – the default implementation requires a ConverterOptions instance
        Converter converter = new Converter(new ConverterOptions());

        // Act – convert the ByteBuffer to a Map
        Map<?, ?> result = ByteBufferConversions.toMap(buffer, converter);

        // Assert – the map must contain an entry for each byte, indexed by its position
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map size must match the number of bytes in the buffer", data.length, result.size());

        for (int i = 0; i < data.length; i++) {
            Object key = i;                     // keys are the zero‑based indexes
            Object value = result.get(key);    // values are the corresponding Byte objects
            assertNotNull("Value for key " + i + " should not be null", value);
            assertTrue("Value for key " + i + " should be a Byte", value instanceof Byte);
            assertEquals("Byte value at index " + i + " is incorrect",
                    Byte.valueOf(data[i]), value);
        }
    }
}
