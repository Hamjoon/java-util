package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.sql.Time;

public class DateConversions_toLocalTime_13_STest {

    @Test
    public void testToLocalTime() {
        // 1. Convert java.sql.Time to LocalTime
        Time sqlTime = Time.valueOf("13:45:30");
        LocalTime fromSql = DateConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(13, 45, 30), fromSql);

        // 2. Convert a valid time String to LocalTime
        LocalTime fromString = DateConversions.toLocalTime("09:15:05", null);
        assertEquals(LocalTime.of(9, 15, 5), fromString);

        // 3. Pass a LocalTime instance – should return the same instance
        LocalTime original = LocalTime.of(23, 59, 59);
        LocalTime fromLocal = DateConversions.toLocalTime(original, null);
        assertSame("When the source is already a LocalTime the same instance should be returned",
                   original, fromLocal);
    }
}
