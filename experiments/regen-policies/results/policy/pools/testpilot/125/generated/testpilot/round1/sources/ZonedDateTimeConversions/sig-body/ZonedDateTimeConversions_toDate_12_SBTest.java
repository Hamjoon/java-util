package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toDate_12_SBTest {

    @Test
    public void testToDate() {
        // 1. Convert a ZonedDateTime (UTC) to Date – the epoch milliseconds must match.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        Date expectedFromZdt = Date.from(zdt.toInstant());

        Date actualFromZdt = ZonedDateTimeConversions.toDate(zdt, null);
        assertEquals("Date created from ZonedDateTime should match the instant", expectedFromZdt, actualFromZdt);

        // 2. Convert a plain Long (epoch millis) to Date – should produce the same instant.
        long epochMillis = 1_600_000_000_000L; // an arbitrary timestamp
        Date expectedFromLong = new Date(epochMillis);

        Date actualFromLong = ZonedDateTimeConversions.toDate(Long.valueOf(epochMillis), null);
        assertEquals("Date created from Long epoch millis should match", expectedFromLong, actualFromLong);
    }
}
