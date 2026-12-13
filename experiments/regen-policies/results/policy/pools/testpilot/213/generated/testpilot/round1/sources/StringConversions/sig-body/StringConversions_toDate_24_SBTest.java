package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

public class StringConversions_toDate_24_SBTest {

    @Test
    public void testToDate() {
        // 1. Null input should return null
        assertNull("toDate(null) should return null", StringConversions.toDate(null, null));

        // 2. ZonedDateTime input should be converted to an equivalent java.util.Date
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC"));
        Date expectedDate = Date.from(zdt.toInstant());
        Date actualDate = StringConversions.toDate(zdt, null);
        assertNotNull("Conversion of ZonedDateTime should not be null", actualDate);
        assertEquals("Converted Date should match the instant of the ZonedDateTime", expectedDate.getTime(), actualDate.getTime());

        // 3. ISO‑8601 string input should be parsed to the same instant
        String isoString = "2021-12-31T23:59:59Z";
        ZonedDateTime parsedZdt = ZonedDateTime.parse(isoString);
        Date expectedFromString = Date.from(parsedZdt.toInstant());
        Date actualFromString = StringConversions.toDate(isoString, null);
        assertNotNull("Conversion of ISO‑8601 string should not be null", actualFromString);
        assertEquals("Converted Date from string should match parsed instant", expectedFromString.getTime(), actualFromString.getTime());
    }
}
