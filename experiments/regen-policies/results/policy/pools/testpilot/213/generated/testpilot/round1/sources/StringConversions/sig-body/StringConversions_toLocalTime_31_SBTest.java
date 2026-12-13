package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class StringConversions_toLocalTime_31_SBTest {

    @Test
    public void testToLocalTime() {
        // 1. Direct LocalTime parsing succeeds
        LocalTime direct = StringConversions.toLocalTime("13:45:30", null);
        assertEquals(LocalTime.of(13, 45, 30), direct);

        // 2. Fallback to ZonedDateTime parsing – should extract the local time part
        String zonedString = "2023-03-15T09:15:00+01:00[Europe/Paris]";
        LocalTime fromZoned = StringConversions.toLocalTime(zonedString, null);
        assertEquals(LocalTime.of(9, 15, 0), fromZoned);

        // 3. Completely unparsable string – method should return null
        LocalTime unparsable = StringConversions.toLocalTime("not a time", null);
        assertNull(unparsable);
    }
}
