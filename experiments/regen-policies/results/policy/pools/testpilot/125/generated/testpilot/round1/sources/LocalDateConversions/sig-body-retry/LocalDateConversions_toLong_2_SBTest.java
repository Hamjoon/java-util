package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to pass {@link java.time.Instant} and {@link java.util.Date}
 * which caused a {@code ClassCastException} because {@code LocalDateConversions.toLong}
 * expects a {@link java.time.LocalDate}. This fixed version supplies a proper
 * {@code LocalDate} instance and verifies that the conversion returns the expected
 * epoch‑day value.
 */
public class LocalDateConversions_toLong_2_SBTest {

    @Test
    public void testToLong_WithLocalDate() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Create a LocalDate from the current instant using the system default zone
        Instant nowInstant = Instant.now();
        LocalDate localDate = nowInstant.atZone(ZoneId.systemDefault()).toLocalDate();

        // Expected value is the epoch‑day of the LocalDate
        long expectedEpochDay = localDate.toEpochDay();

        // Act
        long actualEpochDay = LocalDateConversions.toLong(localDate, converter);

        // Assert
        assertEquals("LocalDate conversion to long (epoch‑day) failed", expectedEpochDay, actualEpochDay);
    }
}
