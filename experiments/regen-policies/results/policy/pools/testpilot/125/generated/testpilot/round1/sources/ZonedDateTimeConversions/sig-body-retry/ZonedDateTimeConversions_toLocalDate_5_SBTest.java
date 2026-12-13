package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2023, 5, 15);

        // Act: invoke the method under test using a non‑null Converter instance
        Converter converter = new Converter();               // <-- provide a real Converter
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, converter);

        // Assert: the returned LocalDate matches the date component of the ZonedDateTime
        assertEquals("The LocalDate extracted from the ZonedDateTime should match the expected date",
                     expected, actual);
    }
}
