package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // Arrange: create a map that contains a value that should be converted to a Byte
        Map<String, Object> sourceMap = new CompactMap<>();
        sourceMap.put("value", "123");   // the raw value is a String

        // Create a mock Converter that knows how to convert the raw value to a Byte
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert the String "123" to Byte, return the expected Byte
        Mockito.when(mockConverter.convert("123", Byte.class)).thenReturn((byte) 123);

        // Act: invoke the method under test
        Byte result = MapConversions.toByte(sourceMap, mockConverter);

        // Assert: the result should be the Byte value produced by the mock converter
        assertEquals(Byte.valueOf((byte) 123), result);
    }
}
