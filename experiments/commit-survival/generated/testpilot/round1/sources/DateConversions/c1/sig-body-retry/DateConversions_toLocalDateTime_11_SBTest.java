package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toLocalDateTime_11_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Case 1: Convert a java.util.Date that represents a ZonedDateTime.
        // The method should strip the zone and return the same local date‑time.
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneId.of("UTC"));
        Date date = Date.from(zoned.toInstant());               // java.util.Date representation
        LocalDateTime expected = zoned.toLocalDateTime();       // what we expect after conversion
        LocalDateTime actual = DateConversions.toLocalDateTime(date, ZoneId.of("UTC"));
        assertEquals("LocalDateTime should match the one derived from the ZonedDateTime", expected, actual);

        // Case 2: null input – the conversion should safely return null rather than throwing.
        assertNull("Conversion of null should return null", DateConversions.toLocalDateTime(null, null));
    }
}
