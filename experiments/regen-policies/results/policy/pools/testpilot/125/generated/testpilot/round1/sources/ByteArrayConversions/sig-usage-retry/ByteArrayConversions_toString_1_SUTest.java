package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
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
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // The ByteArrayConversions implementation queries the converter for its options
        // (specifically the charset).  Stub those calls so the method under test can run
        // without throwing NPE.
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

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

        // Verify that no further interactions (including a second convert call) occurred
        Mockito.verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
