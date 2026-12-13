package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DateConversions_toOffsetDateTime_10_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Pass an OffsetDateTime – the method should return the same instance.
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime resultFromOffset = DateConversions.toOffsetDateTime(now, null);
        assertSame("When the source is already an OffsetDateTime the same instance should be returned",
                now, resultFromOffset);

        // 2. Pass a java.util.Date – it should be converted to an OffsetDateTime with the same instant.
        Date date = new Date(1633072800000L); // 2021‑10‑01T00:00:00Z
        OffsetDateTime resultFromDate = DateConversions.toOffsetDateTime(date, null);
        assertEquals("Instant of the converted OffsetDateTime must match the Date's instant",
                Instant.ofEpochMilli(date.getTime()), resultFromDate.toInstant());

        // 3. Pass an ISO‑8601 string – it should be parsed correctly.
        String isoString = "2022-03-15T10:20:30+01:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime resultFromString = DateConversions.toOffsetDateTime(isoString, null);
        assertEquals("String should be parsed into the correct OffsetDateTime",
                expectedFromString, resultFromString);
    }
}
