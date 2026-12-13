package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;

/**
 * Fixed unit test for {@link DateConversions#toOffsetDateTime(Object, ZoneId)}.
 * <p>
 * The original test passed {@code null} as the {@code ZoneId} argument.  The
 * implementation of {@code DateConversions.toOffsetDateTime} dereferences the
 * supplied {@code ZoneId} when converting a {@code java.util.Date} to an
 * {@code OffsetDateTime}, which caused a {@code NullPointerException}.  The
 * test now supplies a non‑null {@code ZoneId} (UTC) for all conversion calls.
 * </p>
 */
public class DateConversions_toOffsetDateTime_10_STest {

    private static final ZoneId UTC = ZoneId.of("UTC");

    @Test
    public void testToOffsetDateTime() {
        // 1. Null input should return null
        assertNull(DateConversions.toOffsetDateTime(null, UTC));

        // 2. Passing an OffsetDateTime should return an equal value
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime fromOffset = DateConversions.toOffsetDateTime(now, UTC);
        assertNotNull(fromOffset);
        assertEquals(now, fromOffset);

        // 3. ISO‑8601 string should be parsed correctly
        String isoString = "2023-05-10T12:34:56+03:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime fromString = DateConversions.toOffsetDateTime(isoString, UTC);
        assertNotNull(fromString);
        assertEquals(expectedFromString, fromString);

        // 4. java.util.Date should be converted preserving the instant
        Instant instant = Instant.parse("2023-05-10T09:34:56Z"); // same instant as the ISO string above
        Date date = Date.from(instant);
        OffsetDateTime fromDate = DateConversions.toOffsetDateTime(date, UTC);
        assertNotNull(fromDate);
        assertEquals(instant, fromDate.toInstant());
    }
}
