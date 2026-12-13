package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

/**
 * Tests for {@link LocalDateConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toZonedDateTime_4_STest {

    /**
     * The {@code LocalDateConversions#toZonedDateTime} method is intended to convert
     * {@link LocalDate} instances to {@link ZonedDateTime}.  Supplying a
     * {@link ZonedDateTime} is not supported and results in a {@code ClassCastException}
     * (the implementation casts the source to {@code LocalDate} without checking).
     * This test verifies that the exception is thrown.
     */
    @Test
    public void testToZonedDateTimeWithZonedDateTimeThrows() {
        try {
            ZonedDateTime now = ZonedDateTime.now();
            LocalDateConversions.toZonedDateTime(now, null);
            fail("Expected ClassCastException when passing a ZonedDateTime to LocalDateConversions.toZonedDateTime");
        } catch (ClassCastException expected) {
            // expected behaviour
        }
    }

    /**
     * When the source object is a {@link LocalDate} it should be converted to a
     * {@link ZonedDateTime} at the start of the day in the system default zone.
     */
    @Test
    public void testToZonedDateTimeFromLocalDate() {
        LocalDate localDate = LocalDate.of(2021, 5, 15);
        ZonedDateTime expected = localDate.atStartOfDay(ZoneId.systemDefault());

        // The conversion logic for LocalDate does not require any interaction with the
        // Converter, but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(localDate, mockConverter);

        assertEquals("LocalDate should be converted to start‑of‑day ZonedDateTime",
                     expected, result);
    }
}
