package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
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
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 8, 15, 10, 20, 30, 0, ZoneOffset.UTC);
        LocalDate expectedDate = expectedZdt.toLocalDate();

        // Mock a Converter that will return the expected ZonedDateTime when asked to convert the source.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act
        LocalDate actualDate = LocalDateTimeConversions.toLocalDate(source, mockConverter);

        // Assert
        assertEquals("The converted LocalDate should match the date part of the ZonedDateTime returned by the mock converter.",
                     expectedDate, actualDate);
    }
}
