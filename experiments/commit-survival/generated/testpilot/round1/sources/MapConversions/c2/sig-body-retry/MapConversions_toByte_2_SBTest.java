package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // Arrange: create a mock Converter that will be used by MapConversions.toByte
        Converter mockConverter = mock(Converter.class);
        Integer sourceValue = Integer.valueOf(42);
        Byte expected = Byte.valueOf((byte) 42);

        // The MapConversions.toByte implementation expects a Map as its first argument.
        // We therefore wrap the Integer value inside a Map. The exact key used by the
        // implementation is not public API, but the current implementation looks for
        // the entry with key "value". Adjust the key if the implementation changes.
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", sourceValue);

        // The Converter contract used by MapConversions is: convert(Object from, Class<T> toClass)
        // We set up the mock to return the expected Byte when called with the source Integer and Byte.class
        when(mockConverter.convert(sourceValue, Byte.class)).thenReturn(expected);

        // Act: invoke the method under test
        Byte result = MapConversions.toByte(sourceMap, mockConverter);

        // Assert: the result should be the Byte returned by the mock Converter
        assertEquals("The converted Byte value should match the mock's return value", expected, result);

        // Verify that the mock Converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(sourceValue, Byte.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
