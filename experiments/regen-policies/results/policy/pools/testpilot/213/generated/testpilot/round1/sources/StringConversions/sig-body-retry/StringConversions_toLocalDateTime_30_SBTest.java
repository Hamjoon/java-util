package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test passed {@link ZonedDateTime} and {@link Date} instances directly to
 * {@code StringConversions.toLocalDateTime}.  The implementation expects a {@link String}
 * (or a {@link LocalDateTime}) and therefore threw a {@code ClassCastException}
 * when a {@code ZonedDateTime} was supplied.  This fixed version supplies ISO‑8601
 * string representations that the conversion routine can parse, while still
 * verifying that the resulting {@link LocalDateTime} matches the expected value.
 */
public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Ensure the JVM default zone is UTC so that Date → LocalDateTime conversion is deterministic.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // -----------------------------------------------------------------
            // 1) ZonedDateTime expressed as an ISO‑8601 string.
            // -----------------------------------------------------------------
            ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
            String zdtIsoString = zdt.toLocalDateTime().toString(); // "2023-05-10T15:30:45"
            LocalDateTime expectedLdt = zdt.toLocalDateTime();

            LocalDateTime actualLdt = StringConversions.toLocalDateTime(zdtIsoString, (Converter) null);
            assertEquals("LocalDateTime derived from ZonedDateTime string should match", expectedLdt, actualLdt);

            // -----------------------------------------------------------------
            // 2) java.util.Date expressed as an ISO‑8601 instant string.
            // -----------------------------------------------------------------
            Date date = Date.from(zdt.toInstant());
            // Instant string includes the trailing 'Z' (UTC) which the parser understands.
            String dateIsoString = date.toInstant().toString(); // e.g. "2023-05-10T15:30:45Z"

            LocalDateTime ldtFromDate = StringConversions.toLocalDateTime(dateIsoString, (Converter) null);
            assertEquals("LocalDateTime derived from Date string should match ZonedDateTime's LocalDateTime",
                         expectedLdt, ldtFromDate);

            // -----------------------------------------------------------------
            // 3) Null input – should return null rather than throwing.
            // -----------------------------------------------------------------
            assertNull("Null input must yield null result",
                       StringConversions.toLocalDateTime(null, (Converter) null));
        } finally {
            // Restore original default time zone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }
}
