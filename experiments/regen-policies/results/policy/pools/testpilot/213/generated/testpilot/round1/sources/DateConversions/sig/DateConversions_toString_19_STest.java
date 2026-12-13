package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toString(Object, Converter)}.
 */
public class DateConversions_toString_19_STest {

    @Test
    public void testToString() {
        // Arrange: create a dummy source object and a mock Converter that will be used by DateConversions
        Object source = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The contract of Converter (in this library) is: Object convert(Object from, Class<?> toClass)
        Mockito.when(mockConverter.convert(source, String.class)).thenReturn("mocked-string");

        // Act: invoke the method under test
        String result = DateConversions.toString(source, mockConverter);

        // Assert: the result should be the value returned by the mock Converter
        assertEquals("mocked-string", result);
        // Verify that the Converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, String.class);
    }
}
