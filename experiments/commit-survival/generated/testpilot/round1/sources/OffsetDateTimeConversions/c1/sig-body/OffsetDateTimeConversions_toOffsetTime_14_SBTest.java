package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toOffsetTime_14_SBTest {

    @Test
    public void testToOffsetTime() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 45, 123456789, // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 0) // +02:00 offset
        );
        OffsetTime expected = odt.toOffsetTime();

        // Act: invoke the conversion method
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, null);

        // Assert: the returned OffsetTime matches the expected value
        assertEquals("Converted OffsetTime should match the original OffsetDateTime's time component",
                expected, actual);

        // Additional check: passing an incompatible type should result in a ClassCastException
        try {
            OffsetDateTimeConversions.toOffsetTime("not an OffsetDateTime", null);
            fail("Expected ClassCastException when input is not an OffsetDateTime");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
