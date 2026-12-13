package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toString_16_STest {

    @Test
    public void testToString() {
        // Arrange: create a LocalDateTime instance and a mock Converter
        LocalDateTime dateTime = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(dateTime, String.class)).thenReturn("2023-01-01T12:34:56");

        // Act: invoke the method under test
        String result = LocalDateTimeConversions.toString(dateTime, mockConverter);

        // Assert: verify the result and that the converter was used correctly
        assertEquals("2023-01-01T12:34:56", result);
        verify(mockConverter).convert(dateTime, String.class);
    }
}
