package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code CalendarConversions.toString(Object, Converter)} method.
 * The test verifies that the method delegates to the supplied {@link Converter}
 * to obtain a {@code String} representation of the supplied object.
 */
public class CalendarConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange: create a dummy source object and a mock Converter.
        Object source = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the mock to return a known string when asked to convert the source to String.
        Mockito.when(mockConverter.convert(source, String.class)).thenReturn("mockedString");

        // Act: invoke the method under test.
        String result = CalendarConversions.toString(source, mockConverter);

        // Assert: the result should be the value supplied by the mock.
        assertEquals("mockedString", result);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, String.class);
    }
}
