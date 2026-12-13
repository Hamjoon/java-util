package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ByteArrayConversions.toStringBuffer(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuffer_5_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that will be asked to convert a byte array to a String
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] source = new byte[] { 10, 20, 30 };
        String expectedString = "converted-byte-array";

        // The Converter contract used by ByteArrayConversions is: convert(Object, Class<T>)
        Mockito.when(mockConverter.convert(source, String.class)).thenReturn(expectedString);

        // Act – invoke the method under test
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, mockConverter);

        // Assert – the returned StringBuffer must contain exactly the string supplied by the mock
        assertEquals(new StringBuffer(expectedString), result);

        // Verify – the mock Converter must have been called once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, String.class);
    }
}
