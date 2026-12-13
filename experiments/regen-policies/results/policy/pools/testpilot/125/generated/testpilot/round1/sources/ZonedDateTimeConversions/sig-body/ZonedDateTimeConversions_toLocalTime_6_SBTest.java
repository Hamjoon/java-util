package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalTime_6_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 45, 0,        // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );
        LocalTime expected = LocalTime.of(15, 30, 45);

        // Act: invoke the method under test (converter argument is not used for ZonedDateTime input)
        LocalTime actual = ZonedDateTimeConversions.toLocalTime(zdt, null);

        // Assert: the returned LocalTime matches the time component of the original ZonedDateTime
        assertEquals("The LocalTime extracted from ZonedDateTime should match the original time component",
                     expected, actual);
    }
}
