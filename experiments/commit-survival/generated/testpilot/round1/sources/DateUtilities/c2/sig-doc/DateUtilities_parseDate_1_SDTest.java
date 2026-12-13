package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;

public class DateUtilities_parseDate_1_SDTest {

    @Test
    public void testParseDate() {
        // null input should return null
        assertNull(DateUtilities.parseDate(null));

        // empty string should return null
        assertNull(DateUtilities.parseDate(""));

        // ISO date without timezone – should be interpreted as start of day in the system default zone
        String isoDate = "2023-03-15";
        Date parsedDate = DateUtilities.parseDate(isoDate);
        ZonedDateTime expectedZdt = LocalDate.parse(isoDate)
                                            .atStartOfDay(ZoneId.systemDefault());
        assertEquals(Date.from(expectedZdt.toInstant()), parsedDate);

        // ISO datetime with explicit offset – the offset must be honoured
        String isoWithOffset = "2023-03-15T12:34:56+02:00";
        Date parsedWithOffset = DateUtilities.parseDate(isoWithOffset);
        // 12:34:56+02:00 is the same instant as 10:34:56Z
        Instant expectedInstant = Instant.parse("2023-03-15T10:34:56Z");
        assertEquals(Date.from(expectedInstant), parsedWithOffset);

        // Excess content should cause an IllegalArgumentException
        String badInput = "2023-03-15 extra";
        try {
            DateUtilities.parseDate(badInput);
            fail("Expected IllegalArgumentException for input with excess content");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
