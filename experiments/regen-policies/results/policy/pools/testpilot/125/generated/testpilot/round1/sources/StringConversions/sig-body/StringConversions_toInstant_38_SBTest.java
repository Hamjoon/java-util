package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.util.Date;

public class StringConversions_toInstant_38_SBTest {

    @Test
    public void testToInstant() {
        // 1. Null input should return null
        assertNull(StringConversions.toInstant(null, null));

        // 2. String ISO-8601 UTC should be parsed correctly
        String isoUtc = "2023-01-02T03:04:05Z";
        Instant expectedInstant = Instant.parse(isoUtc);
        Instant actualInstant = StringConversions.toInstant(isoUtc, null);
        assertEquals("String ISO-8601 UTC conversion failed", expectedInstant, actualInstant);

        // 3. java.util.Date should be converted to the same instant (epoch milliseconds)
        Date date = new Date(0L); // epoch
        Instant epochInstant = Instant.ofEpochMilli(0L);
        assertEquals("Date conversion failed", epochInstant, StringConversions.toInstant(date, null));

        // 4. java.time.Instant should be returned unchanged
        Instant now = Instant.now();
        assertEquals("Instant conversion failed", now, StringConversions.toInstant(now, null));

        // 5. ZonedDateTime with a non‑UTC offset should be converted to its instant correctly
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.ofHours(2));
        Instant expectedFromZdt = zdt.toInstant();
        assertEquals("ZonedDateTime conversion failed", expectedFromZdt, StringConversions.toInstant(zdt, null));
    }
}
