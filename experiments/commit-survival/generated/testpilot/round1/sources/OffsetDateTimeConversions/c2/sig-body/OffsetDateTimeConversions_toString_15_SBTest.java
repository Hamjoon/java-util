package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class OffsetDateTimeConversions_toString_15_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(5, 30)); // +05:30 offset

        // Act: invoke the conversion method (converter argument is unused, pass null)
        String result = OffsetDateTimeConversions.toString(odt, null);

        // Assert: the result must match the ISO_OFFSET_DATE_TIME format
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        assertEquals("The formatted string should match ISO_OFFSET_DATE_TIME", expected, result);

        // Additional check: passing an incompatible type should throw ClassCastException
        try {
            OffsetDateTimeConversions.toString("not an OffsetDateTime", null);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
