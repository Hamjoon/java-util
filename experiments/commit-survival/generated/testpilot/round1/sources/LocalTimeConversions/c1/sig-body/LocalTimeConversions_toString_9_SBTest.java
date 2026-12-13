package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class LocalTimeConversions_toString_9_SBTest {

    @Test
    public void testToString() {
        // Normal conversion – LocalTime should be formatted using ISO_LOCAL_TIME
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        String actual = LocalTimeConversions.toString(time, null);
        assertEquals("The formatted string should match ISO_LOCAL_TIME output", expected, actual);

        // Edge case – passing an object that is not a LocalTime should result in ClassCastException
        Object notATime = new Object();
        try {
            LocalTimeConversions.toString(notATime, null);
            fail("Expected ClassCastException when converting a non‑LocalTime object");
        } catch (ClassCastException e) {
            // Expected path – nothing to do
        }
    }
}
