package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ZonedDateTimeConversions_toString_15_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45,       // hour, minute, second
                123_456_789,      // nanosecond
                ZoneId.of("UTC")  // zone
        );

        // Act: convert to String using the static method
        String result = ZonedDateTimeConversions.toString(zdt, null);

        // Expected ISO-8601 representation (the same formatter used inside the method)
        String expected = DateTimeFormatter.ISO_DATE_TIME.format(zdt);

        // Assert: the result matches the expected ISO string
        assertEquals("The formatted string should match ISO_DATE_TIME output", expected, result);

        // Additional check: passing an object of the wrong type should cause a ClassCastException
        try {
            ZonedDateTimeConversions.toString("not a ZonedDateTime", null);
            fail("Expected ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
