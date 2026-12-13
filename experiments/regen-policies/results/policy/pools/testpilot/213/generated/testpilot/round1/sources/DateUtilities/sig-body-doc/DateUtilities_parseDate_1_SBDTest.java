package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.*;
import java.util.Date;

public class DateUtilities_parseDate_1_SBDTest {

    @Test
    public void testParseDate() {
        // null and empty input should return null
        assertNull("null input should return null", DateUtilities.parseDate(null));
        assertNull("empty string should return null", DateUtilities.parseDate(""));

        // ISO‑8601 UTC format – the result must match the exact instant
        String utcString = "2023-08-15T12:34:56Z";
        Date utcDate = DateUtilities.parseDate(utcString);
        assertNotNull("UTC string should be parsed to a non‑null Date", utcDate);
        Instant expectedUtcInstant = Instant.parse(utcString);
        assertEquals("Parsed UTC date does not match expected instant",
                Date.from(expectedUtcInstant), utcDate);

        // ISO‑8601 without timezone – should be interpreted using the system default zone
        String noTzString = "2023-08-15T12:34:56";
        Date noTzDate = DateUtilities.parseDate(noTzString);
        assertNotNull("No‑timezone string should be parsed to a non‑null Date", noTzDate);
        LocalDateTime ldt = LocalDateTime.parse(noTzString);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Instant expectedNoTzInstant = zdt.toInstant();
        assertEquals("Parsed date without timezone does not match expected instant",
                Date.from(expectedNoTzInstant), noTzDate);

        // Additional sanity check using Hamcrest matcher
        assertThat("Timestamp should equal expected value",
                noTzDate.getTime(),
                Matchers.equalTo(Date.from(expectedNoTzInstant).getTime()));
    }
}
