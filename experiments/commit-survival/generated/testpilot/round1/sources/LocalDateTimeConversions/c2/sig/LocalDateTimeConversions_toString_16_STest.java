package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link LocalDateTimeConversions#toString(Object, Converter)}.
 */
public class LocalDateTimeConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange: create a LocalDateTime instance and a mock Converter
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define the expected string representation
        String expected = "2023-05-10T15:30:45.123456789";

        // Stub the converter to return the expected string when asked to convert the LocalDateTime to String
        Mockito.when(mockConverter.convert(eq(ldt), eq(String.class))).thenReturn(expected);

        // Act: invoke the method under test
        String actual = LocalDateTimeConversions.toString(ldt, mockConverter);

        // Assert: the result should match the expected string
        assertEquals("The conversion result should match the stubbed value", expected, actual);

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(ldt), eq(String.class));
    }
}
