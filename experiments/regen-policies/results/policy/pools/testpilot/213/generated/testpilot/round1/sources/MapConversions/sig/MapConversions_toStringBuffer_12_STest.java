package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link MapConversions#toStringBuffer(Object, Converter)}.
 */
public class MapConversions_toStringBuffer_12_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – a dummy object and a mock Converter that pretends to convert it to a String
        Object dummy = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dummy, String.class)).thenReturn("converted");

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(dummy, mockConverter);

        // Assert – the returned StringBuffer contains the value supplied by the mock
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("converted", result.toString());

        // Verify – the converter was asked exactly once to convert the object to a String
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, String.class);
    }
}
