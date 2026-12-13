package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

public class DateConversions_toMonthDay_18_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange: a UTC instant that will fall on the previous day in the target zone
        Instant instant = Instant.parse("2023-05-01T01:00:00Z");
        Date date = Date.from(instant);

        // Set the default time zone to America/Los_Angeles (UTC‑7 in May)
        ZoneId zoneId = ZoneId.of("America/Los_Angeles");
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(zoneId));

            // Act: invoke the method under test (converter not needed for this scenario)
            MonthDay result = DateConversions.toMonthDay(date, null);

            // Assert: the local date in Los_Angeles is 2023‑04‑30, so MonthDay should be April 30
            MonthDay expected = MonthDay.of(4, 30);
            assertEquals("MonthDay conversion did not produce the expected value", expected, result);
        } finally {
            // Restore original default time zone
            TimeZone.setDefault(original);
        }
    }
}
