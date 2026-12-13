package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.sql.Time;

public class StringConversions_toLocalTime_31_STest {

    @Test
    public void testToLocalTime() {
        // 1. Convert from a well‑formed string
        LocalTime fromString = StringConversions.toLocalTime("12:34:56", null);
        assertEquals(LocalTime.of(12, 34, 56), fromString);

        // 2. Pass an existing LocalTime – should be returned unchanged (same instance)
        LocalTime now = LocalTime.now();
        LocalTime fromLocalTime = StringConversions.toLocalTime(now, null);
        assertSame(now, fromLocalTime);

        // 3. Convert from java.sql.Time
        Time sqlTime = Time.valueOf("08:15:00");
        LocalTime fromSqlTime = StringConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(8, 15, 0), fromSqlTime);

        // 4. Null input should yield null result
        assertNull(StringConversions.toLocalTime(null, null));

        // 5. Unsupported type should throw IllegalArgumentException
        try {
            StringConversions.toLocalTime(12345, null);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
