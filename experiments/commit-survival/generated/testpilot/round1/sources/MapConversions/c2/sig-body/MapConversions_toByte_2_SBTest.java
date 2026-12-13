package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // Arrange: create a mock Converter that will be used by MapConversions.toByte
        Converter mockConverter = mock(Converter.class);
        Integer source = Integer.valueOf(42);
        Byte expected = Byte.valueOf((byte)42);

        // The Converter contract used by MapConversions is: convert(Object from, Class<T> toClass)
        // We set up the mock to return the expected Byte when called with the source Integer and Byte.class
        when(mockConverter.convert(source, Byte.class)).thenReturn(expected);

        // Act: invoke the method under test
        Byte result = MapConversions.toByte(source, mockConverter);

        // Assert: the result should be the Byte returned by the mock Converter
        assertEquals("The converted Byte value should match the mock's return value", expected, result);

        // Verify that the mock Converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(source, Byte.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
