package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.Date;

public class DateConversions_toOffsetDateTime_10_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Null input should return null
        assertNull(DateConversions.toOffsetDateTime(null, null));

        // 2. Passing an OffsetDateTime should return an equal value
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime fromOffset = DateConversions.toOffsetDateTime(now, null);
        assertNotNull(fromOffset);
        assertEquals(now, fromOffset);

        // 3. ISO‑8601 string should be parsed correctly
        String isoString = "2023-05-10T12:34:56+03:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime fromString = DateConversions.toOffsetDateTime(isoString, null);
        assertNotNull(fromString);
        assertEquals(expectedFromString, fromString);

        // 4. java.util.Date should be converted preserving the instant
        Instant instant = Instant.parse("2023-05-10T09:34:56Z"); // same instant as the ISO string above
        Date date = Date.from(instant);
        OffsetDateTime fromDate = DateConversions.toOffsetDateTime(date, null);
        assertNotNull(fromDate);
        assertEquals(instant, fromDate.toInstant());
    }
}
