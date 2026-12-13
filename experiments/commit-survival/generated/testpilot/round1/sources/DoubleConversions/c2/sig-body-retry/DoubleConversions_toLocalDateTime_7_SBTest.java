package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.time.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test attempted to pass a variety of non‑Double objects directly to the method,
 * which caused a {@code ClassCastException} because {@code DoubleConversions.toLocalDateTime}
 * expects a {@code Double} (representing epoch seconds) when no {@link Converter} is supplied.
 *
 * This fixed test verifies:
 * <ul>
 *   <li>Correct conversion from a {@code Double} epoch‑seconds value to {@code LocalDateTime}
 *       using the default time‑zone (forced to UTC for determinism).</li>
 *   <li>Delegation to a supplied {@link Converter} for non‑Double inputs, with the result
 *       stripped of its zone.</li>
 *   <li>That unsupported input types without a converter result in an {@code IllegalArgumentException}.</li>
 * </ul>
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime_FromDouble() {
        // Force a deterministic default zone for the test
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 1. Double representing whole seconds since the epoch
            double epochSeconds = 1683718245.0; // 2023‑05‑10T12:30:45Z
            LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1683718245L), ZoneId.of("UTC"));
            assertEquals(expected, DoubleConversions.toLocalDateTime(epochSeconds, null));

            // 2. Double with fractional seconds (millisecond precision)
            double epochSecondsWithFraction = 1683718245.123; // 2023‑05‑10T12:30:45.123Z
            Instant instant = Instant.ofEpochSecond(1683718245L, 123_000_000L);
            expected = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
            assertEquals(expected, DoubleConversions.toLocalDateTime(epochSecondsWithFraction, null));
        } finally {
            // Restore original default zone
            TimeZone.setDefault(originalZone);
        }
    }

    @Test
    public void testToLocalDateTime_DelegatesToConverter() {
        // Force a deterministic default zone for the test
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Prepare a ZonedDateTime that the mock converter will return
            LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
            ZonedDateTime zdt = ZonedDateTime.of(ldt, ZoneId.of("America/New_York"));

            // Custom object that cannot be handled directly
            Object custom = new Object();

            // Mock converter – when asked to convert the custom object to ZonedDateTime,
            // it returns the prepared ZonedDateTime.
            Converter mockConverter = mock(Converter.class);
            when(mockConverter.convert(eq(custom), eq(ZonedDateTime.class))).thenReturn(zdt);

            // The method under test should delegate to the converter and then strip the zone.
            assertEquals(ldt, DoubleConversions.toLocalDateTime(custom, mockConverter));

            // Verify that the converter was called exactly once with the expected arguments.
            verify(mockConverter, times(1)).convert(eq(custom), eq(ZonedDateTime.class));
        } finally {
            // Restore original default zone
            TimeZone.setDefault(originalZone);
        }
    }

    @Test
    public void testToLocalDateTime_UnsupportedInputWithoutConverter() {
        // Force a deterministic default zone for the test
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Passing a String without a Converter should result in an IllegalArgumentException
            String isoString = "2023-05-10T12:30:45";
            assertThrows(IllegalArgumentException.class,
                    () -> DoubleConversions.toLocalDateTime(isoString, null));
        } finally {
            // Restore original default zone
            TimeZone.setDefault(originalZone);
        }
    }
}
