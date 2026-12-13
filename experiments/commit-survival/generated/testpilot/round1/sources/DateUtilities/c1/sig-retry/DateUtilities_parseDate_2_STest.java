package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;

public class DateUtilities_parseDate_2_STest {

    @Test
    public void testParseDate() {
        // Arrange
        ZoneId defaultZone = ZoneId.of("UTC");
        String isoWithOffset = "2023-03-15T12:30:00+02:00";

        // Act – without forcing the default zone
        ZonedDateTime result = DateUtilities.parseDate(isoWithOffset, defaultZone, false);

        // Assert – the parsed zone should be the one supplied in the string
        // DateUtilities returns a zone with ID "GMT+02:00", so we compare the offset instead of the ID.
        assertEquals(ZoneOffset.of("+02:00"), result.getOffset());
        assertEquals(2023, result.getYear());
        assertEquals(3, result.getMonthValue());
        assertEquals(15, result.getDayOfMonth());
        assertEquals(12, result.getHour());
        assertEquals(30, result.getMinute());

        // Act – with ensureDateTimeAlone = true (should force the default zone)
        ZonedDateTime resultForced = DateUtilities.parseDate(isoWithOffset, defaultZone, true);

        // Assert – the zone is forced to the default zone but the instant stays the same
        assertEquals(defaultZone, resultForced.getZone());
        assertEquals(result.toInstant(), resultForced.toInstant());

        // Act & Assert – an invalid date string should result in a DateTimeParseException
        try {
            DateUtilities.parseDate("invalid-date-string", defaultZone, false);
            fail("Expected DateTimeParseException to be thrown for an invalid date string");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(DateTimeParseException.class));
        }
    }
}
