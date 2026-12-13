package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toSqlDate_11_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a UTC ZonedDateTime that, when shifted to America/New_York,
        // falls on the previous calendar day.
        ZonedDateTime utcZdt = ZonedDateTime.of(
                2023, 1, 1, 1, 0, 0, 0, ZoneOffset.UTC);

        // Mock the Converter and its Options to return the desired ZoneId.
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Act: perform the conversion.
        Date sqlDate = ZonedDateTimeConversions.toSqlDate(utcZdt, converter);

        // Assert: the resulting java.sql.Date should represent 2022‑12‑31.
        Date expected = Date.valueOf(LocalDate.of(2022, 12, 31));
        assertEquals("SQL Date should reflect the date after applying the converter's ZoneId",
                     expected, sqlDate);
    }
}
