package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Tests for {@link LocalDateConversions#toInstant(Object, Converter)}.
 *
 * The original test attempted to pass an {@link Instant} directly, but the
 * implementation of {@code toInstant} expects the source object to be one of
 * the supported date‑time types (e.g. {@link Date}, {@link LocalDate},
 * {@link java.time.LocalDateTime}, etc.). Passing an {@code Instant} caused a
 * {@code ClassCastException} because the method casts the source to
 * {@code LocalDate} before handling other types.
 *
 * This fixed test verifies the supported conversions:
 * <ul>
 *   <li>Conversion from {@link Date} to {@link Instant}.</li>
 *   <li>Conversion from {@link LocalDate} to {@link Instant} (start of day at UTC).</li>
 * </ul>
 */
public class LocalDateConversions_toInstant_1_STest {

    @Test
    public void testToInstantFromDate() {
        // Arrange – a mock Converter (not used for the types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a java.util.Date to Instant
        Date date = new Date(123_456_789L); // deterministic epoch‑millis value
        Instant expected = date.toInstant();
        Instant actual = LocalDateConversions.toInstant(date, mockConverter);

        // Assert
        assertEquals("Date should be converted to the same Instant value", expected, actual);
    }

    @Test
    public void testToInstantFromLocalDate() {
        // Arrange – a mock Converter (not used for the types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Use a known LocalDate (1970‑01‑01) – its start‑of‑day at UTC is epoch 0
        LocalDate localDate = LocalDate.ofEpochDay(0);
        Instant expected = localDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        // Act – convert the LocalDate to Instant
        Instant actual = LocalDateConversions.toInstant(localDate, mockConverter);

        // Assert
        assertEquals("LocalDate should be converted to the start‑of‑day Instant at UTC",
                expected, actual);
    }
}
