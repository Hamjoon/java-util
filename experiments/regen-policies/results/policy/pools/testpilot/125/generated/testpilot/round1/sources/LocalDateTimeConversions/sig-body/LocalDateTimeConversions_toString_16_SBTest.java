package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toString_16_SBTest {

    @Test
    public void testToString() {
        // Arrange
        LocalDateTime dateTime = LocalDateTime.of(2021, 12, 31, 23, 59, 59, 0);
        LocalDateTime dateTimeWithNanos = LocalDateTime.of(2021, 12, 31, 23, 59, 59, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act
        String result = LocalDateTimeConversions.toString(dateTime, mockConverter);
        String resultWithNanos = LocalDateTimeConversions.toString(dateTimeWithNanos, mockConverter);

        // Assert
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String expectedWithNanos = dateTimeWithNanos.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals("ISO format without nanos should match", expected, result);
        assertEquals("ISO format with nanos should match", expectedWithNanos, resultWithNanos);
    }
}
