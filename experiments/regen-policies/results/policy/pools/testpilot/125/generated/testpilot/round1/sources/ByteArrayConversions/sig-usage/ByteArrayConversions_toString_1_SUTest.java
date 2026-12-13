package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toString(Object, Converter)}.
 */
public class ByteArrayConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange – a simple byte array and a mock Converter
        byte[] data = new byte[] { 10, 20, 30 };
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock should return a known string when asked to convert the byte array to String
        Mockito.when(mockConverter.convert(data, String.class)).thenReturn("convertedString");

        // Act – invoke the method under test
        String result = ByteArrayConversions.toString(data, mockConverter);

        // Assert – the result should be the value supplied by the mock
        assertEquals("convertedString", result);
        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(data, String.class);

        // Additional sanity check – null input should yield null (no conversion attempted)
        assertNull(ByteArrayConversions.toString(null, mockConverter));
        // Verify that the converter was not called for the null case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
