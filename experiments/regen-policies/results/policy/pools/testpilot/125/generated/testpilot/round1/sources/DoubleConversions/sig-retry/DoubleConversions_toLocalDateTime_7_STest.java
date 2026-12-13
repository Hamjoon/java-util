package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_STest {

    @Test
    public void testToLocalDateTime() {
        // Force the JVM default zone to UTC so the conversion is deterministic
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // A double representing epoch seconds with a fractional part.
            // 1622548800.1234567 seconds = 2021‑06‑01T12:00:00.123456700Z
            double epochDouble = 1622548800.1234567;

            // Expected LocalDateTime (UTC) calculated manually
            long wholeSeconds = (long) epochDouble; // 1622548800
            long nanos = (long) ((epochDouble - wholeSeconds) * 1_000_000_000L); // 123456700
            LocalDateTime expected = LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(wholeSeconds, nanos), ZoneId.of("UTC"));

            // -----------------------------------------------------------------
            // Mock a Converter that returns a non‑null ConverterOptions with a ZoneId.
            // -----------------------------------------------------------------
            Converter mockConverter = Mockito.mock(Converter.class);
            ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
            // The conversion code uses options.getZoneId(); we supply UTC.
            Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
            // Ensure converter.getOptions() returns our mocked options.
            Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
            // -----------------------------------------------------------------

            // Invoke the method under test
            LocalDateTime result = DoubleConversions.toLocalDateTime(epochDouble, mockConverter);

            // Verify the conversion result matches the expected LocalDateTime
            assertEquals("Converted LocalDateTime does not match expected value", expected, result);

            // Additional sanity check: null input should return null
            assertNull("Null input should produce null output",
                    DoubleConversions.toLocalDateTime(null, mockConverter));
        } finally {
            // Restore the original default time zone
            TimeZone.setDefault(originalZone);
        }
    }
}
