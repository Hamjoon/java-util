package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toLocalDate(Object, Converter)}.
 *
 * The current implementation of {@code InstantConversions.toLocalDate} expects the source
 * object to be either an {@link Instant} or a {@link java.util.Date}. Supplying a
 * {@link LocalDate} results in a {@code ClassCastException}. This test reflects that
 * behaviour.
 */
public class InstantConversions_toLocalDate_14_STest {

    @Test(expected = ClassCastException.class)
    public void testToLocalDateWithLocalDateThrows() {
        // a mock Converter – not used for the types we test, but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // 1) When the source object is a LocalDate the method currently throws a ClassCastException
        LocalDate original = LocalDate.of(2023, 5, 17);
        InstantConversions.toLocalDate(original, converter);
    }

    @Test
    public void testToLocalDateFromInstant() {
        // a mock Converter – not used for the types we test, but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // 2) Convert an Instant to a LocalDate (UTC based conversion)
        Instant instant = Instant.parse("2023-05-17T12:34:56Z");
        LocalDate expected = LocalDate.of(2023, 5, 17);
        assertEquals("Instant should be converted to the correct LocalDate",
                expected,
                InstantConversions.toLocalDate(instant, converter));
    }

    @Test
    public void testToLocalDateFromDate() {
        // a mock Converter – not used for the types we test, but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // 3) Convert a java.util.Date (which wraps the same instant) to a LocalDate
        Instant instant = Instant.parse("2023-05-17T12:34:56Z");
        Date date = Date.from(instant);
        LocalDate expected = LocalDate.of(2023, 5, 17);
        assertEquals("Date should be converted to the correct LocalDate",
                expected,
                InstantConversions.toLocalDate(date, converter));
    }
}
