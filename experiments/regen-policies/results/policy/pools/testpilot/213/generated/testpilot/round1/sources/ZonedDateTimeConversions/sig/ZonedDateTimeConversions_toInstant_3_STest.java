package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // 1. ZonedDateTime input
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 30, 15, 0, ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();
        Instant result = ZonedDateTimeConversions.toInstant(zdt, (Converter) null);
        assertEquals("ZonedDateTime should be converted to its Instant representation", expected, result);

        // 2. java.util.Date input
        Date date = Date.from(expected);
        result = ZonedDateTimeConversions.toInstant(date, (Converter) null);
        assertEquals("Date should be converted to the same Instant", expected, result);

        // 3. Long epoch‑millis input
        Long epochMillis = expected.toEpochMilli();
        result = ZonedDateTimeConversions.toInstant(epochMillis, (Converter) null);
        assertEquals("Long epoch‑millis should be converted to the correct Instant", expected, result);

        // 4. ISO‑8601 String input
        String isoString = expected.toString(); // e.g. "2020-05-04T12:30:15Z"
        result = ZonedDateTimeConversions.toInstant(isoString, (Converter) null);
        assertEquals("ISO‑8601 String should be parsed to the correct Instant", expected, result);
    }
}
