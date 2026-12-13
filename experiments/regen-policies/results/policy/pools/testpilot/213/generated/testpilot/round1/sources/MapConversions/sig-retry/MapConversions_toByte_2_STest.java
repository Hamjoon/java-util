package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_STest {

    @Test
    public void testToByte() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Byte.class)))
               .thenReturn((byte) 9);

        // 1. Null input should return null (no conversion attempted)
        assertNull("Null source should produce null", MapConversions.toByte(null, mockConverter));

        // 2. Byte input should be returned unchanged
        Byte sourceByte = (byte) 5;
        Byte resultByte = MapConversions.toByte(sourceByte, mockConverter);
        assertEquals("Byte source should be returned unchanged", sourceByte, resultByte);
        // Verify converter not used for a direct Byte
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // 3. Integer input should be converted via Number.byteValue()
        Integer sourceInt = 123;
        Byte expectedFromInt = sourceInt.byteValue(); // 123 fits in a byte
        assertEquals("Integer should be converted to its byte value",
                expectedFromInt, MapConversions.toByte(sourceInt, mockConverter));

        // 4. String numeric input should be parsed as a Byte
        String sourceString = "45";
        Byte expectedFromString = Byte.valueOf(sourceString);
        assertEquals("String numeric should be parsed to Byte",
                expectedFromString, MapConversions.toByte(sourceString, mockConverter));

        // 5. Unknown type should delegate to the provided Converter.
        // The current implementation of MapConversions expects a Map for unknown types,
        // so we wrap the unknown object in a map under the key "value".
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("value", unknown);

        Byte resultFromConverter = MapConversions.toByte(wrapper, mockConverter);
        assertEquals("Unknown type should be delegated to Converter", Byte.valueOf((byte) 9), resultFromConverter);
        // Verify that the converter was indeed called once for the unknown object
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Byte.class);
    }
}
