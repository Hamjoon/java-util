package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 0, 0,              // hour, minute, second, nano
                ZoneId.of("Europe/Paris")  // zone
        );

        // A mock Converter – the method under test does not use it for a ZonedDateTime input,
        // but the signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zonedDateTime, mockConverter);

        // Assert: the LocalDate part matches the original date component
        LocalDate expected = LocalDate.of(2023, 5, 15);
        assertEquals("The LocalDate extracted from ZonedDateTime should match the original date",
                expected, actual);
    }
}
