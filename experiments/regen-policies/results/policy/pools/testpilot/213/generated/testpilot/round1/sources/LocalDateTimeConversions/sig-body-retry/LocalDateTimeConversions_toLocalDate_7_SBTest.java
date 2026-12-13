package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDate_7_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange
        Object source = "2023-08-15T10:20:30Z";

        // The ZonedDateTime we expect the mock converter to produce.
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 8, 15, 10, 20, 30, 0, ZoneOffset.UTC);
        // The LocalDateTime equivalent (the method under test prefers a LocalDateTime conversion).
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();
        // The LocalDate we ultimately expect.
        LocalDate expectedDate = expectedLdt.toLocalDate();

        // Mock a Converter that will return the expected LocalDateTime when asked to convert the source.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion path inside LocalDateTimeConversions first tries LocalDateTime, then ZonedDateTime.
        Mockito.when(mockConverter.convert(source, LocalDateTime.class)).thenReturn(expectedLdt);
        Mockito.when(mockConverter.convert(source, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act
        LocalDate actualDate = LocalDateTimeConversions.toLocalDate(source, mockConverter);

        // Assert
        assertEquals("The converted LocalDate should match the date part of the LocalDateTime returned by the mock converter.",
                     expectedDate, actualDate);
    }
}
