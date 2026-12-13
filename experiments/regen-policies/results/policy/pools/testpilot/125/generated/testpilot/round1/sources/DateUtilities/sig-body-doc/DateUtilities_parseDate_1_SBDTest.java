package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class DateUtilities_parseDate_1_SBDTest {

    @Test
    public void testParseDate() {
        // null input should return null
        assertNull("Null input should return null", DateUtilities.parseDate(null));

        // empty string should return null
        assertNull("Empty string should return null", DateUtilities.parseDate(""));

        // ISO‑8601 with explicit UTC zone
        String isoWithZ = "2023-01-15T12:34:56Z";
        Date parsedWithZ = DateUtilities.parseDate(isoWithZ);
        assertNotNull("Parsed date for ISO string with Z should not be null", parsedWithZ);
        assertEquals("Parsed date should match Instant parsed from the same string",
                Date.from(Instant.parse(isoWithZ)), parsedWithZ);

        // ISO‑8601 without zone – should use the system default zone
        String isoWithoutZone = "2023-01-15T12:34:56";
        Date parsedWithoutZone = DateUtilities.parseDate(isoWithoutZone);
        assertNotNull("Parsed date for ISO string without zone should not be null", parsedWithoutZone);
        ZonedDateTime expectedZdt = LocalDateTime.parse(isoWithoutZone).atZone(ZoneId.systemDefault());
        assertEquals("Parsed date should match the same local date‑time in the system default zone",
                Date.from(expectedZdt.toInstant()), parsedWithoutZone);
    }
}
