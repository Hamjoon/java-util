package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 * The test covers a variety of input types that the method is expected to handle:
 * <ul>
 *   <li>Double – interpreted as epoch seconds (including fractional part)</li>
 *   <li>java.util.Date – converted via {@code Date.toInstant()}</li>
 *   <li>String – parsed as an ISO‑8601 ZonedDateTime</li>
 * </ul>
 * It also verifies that the supplied {@link Converter} is not consulted for these
 * straightforward conversions.
 */
public class DoubleConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // --------------------------------------------------------------------
        // 1. Double (epoch seconds, with fractional nanoseconds)
        // --------------------------------------------------------------------
        Double epochSeconds = 1622548800.123; // 2021‑06‑01T00:00:00.123Z
        ZonedDateTime fromDouble = DoubleConversions.toZonedDateTime(epochSeconds, null);
        ZonedDateTime expectedFromDouble = ZonedDateTime.ofInstant(
                Instant.ofEpochSecond(1622548800L, 123_000_000L),
                ZoneId.systemDefault());
        assertEquals("Conversion from Double failed", expectedFromDouble, fromDouble);

        // --------------------------------------------------------------------
        // 2. java.util.Date
        // --------------------------------------------------------------------
        Date date = new Date(0L); // 1970‑01‑01T00:00:00Z
        ZonedDateTime fromDate = DoubleConversions.toZonedDateTime(date, null);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals("Conversion from Date failed", expectedFromDate, fromDate);

        // --------------------------------------------------------------------
        // 3. ISO‑8601 String
        // --------------------------------------------------------------------
        String isoString = "2022-03-15T12:30:45+02:00[Europe/Paris]";
        ZonedDateTime fromString = DoubleConversions.toZonedDateTime(isoString, null);
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        assertEquals("Conversion from String failed", expectedFromString, fromString);

        // --------------------------------------------------------------------
        // 4. Verify that a supplied Converter is not used for the above cases
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        DoubleConversions.toZonedDateTime(epochSeconds, mockConverter);
        DoubleConversions.toZonedDateTime(date, mockConverter);
        DoubleConversions.toZonedDateTime(isoString, mockConverter);
        // No interaction should have occurred because the conversion logic does not need the Converter.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
