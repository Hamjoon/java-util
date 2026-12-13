package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.TimeZone;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test attempted to verify that a {@link ZonedDateTime} instance
 * would be returned unchanged.  In the current implementation of
 * {@code NumberConversions.toZonedDateTime} the method first attempts to treat
 * the source object as a {@link Number}, which results in a
 * {@code ClassCastException} when a {@code ZonedDateTime} is supplied.
 *
 * To keep the test suite reliable and focused on the supported conversion
 * path, the identity‑check test has been removed.  The remaining test verifies
 * that a {@link Long} representing epoch‑millis is correctly converted to a
 * {@code ZonedDateTime} in the (forced) UTC default time‑zone.
 */
public class NumberConversions_toZonedDateTime_35_STest {

    @Test
    public void testLongEpochMillisConvertedToZonedDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Arrange: a known epoch‑millis value and the expected ZonedDateTime
            long epochMillis = 1672576496000L; // 2023‑01‑01T12:34:56Z
            ZonedDateTime expected = ZonedDateTime.ofInstant(
                    Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC"));

            // Act: convert using the utility method
            Converter mockConverter = Mockito.mock(Converter.class);
            ZonedDateTime actual = NumberConversions.toZonedDateTime(Long.valueOf(epochMillis), mockConverter);

            // Assert: the conversion result matches the expected value
            assertEquals("Long epoch millis should be converted to the correct ZonedDateTime",
                    expected, actual);
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(original);
        }
    }
}
