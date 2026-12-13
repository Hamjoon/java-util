package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SBDUTest {

    @Test
    public void testParseDate() {
        // Arrange
        ZoneId utc = ZoneId.of("UTC");

        // Act – simple ISO date, ensureDateTimeAlone = true
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31", utc, true);

        // Assert – basic fields and zone
        assertNotNull("Parsed date should not be null", zdt);
        assertEquals(2023, zdt.getYear());
        assertEquals(12,   zdt.getMonthValue());
        assertEquals(31,   zdt.getDayOfMonth());
        assertEquals(0,    zdt.getHour());
        assertEquals(0,    zdt.getMinute());
        assertEquals(0,    zdt.getSecond());
        assertEquals(utc,  zdt.getZone());

        // Act – same string with extra non‑date content, ensureDateTimeAlone = true (should fail)
        try {
            DateUtilities.parseDate("2023-12-31 extra", utc, true);
            fail("Expected IllegalArgumentException because extra content is present and ensureDateTimeAlone is true");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Act – same string with extra content, ensureDateTimeAlone = false (should succeed, ignoring garbage)
        ZonedDateTime zdtLenient = DateUtilities.parseDate("2023-12-31 extra", utc, false);

        // Assert – lenient parsing yields the same date (time part defaults to start of day)
        assertNotNull("Lenient parse should return a date", zdtLenient);
        assertEquals(zdt.toInstant(), zdtLenient.toInstant());
        assertEquals(utc, zdtLenient.getZone());
    }
}
