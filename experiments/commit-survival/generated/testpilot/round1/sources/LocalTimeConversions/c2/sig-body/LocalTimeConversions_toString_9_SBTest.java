package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class LocalTimeConversions_toString_9_SBTest {

    @Test
    public void testToString() {
        // Normal conversion: LocalTime -> ISO_LOCAL_TIME string
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        String actual = LocalTimeConversions.toString(time, null);
        assertEquals("The formatted string should match ISO_LOCAL_TIME", expected, actual);

        // Error case: passing an object that is not a LocalTime should throw ClassCastException
        try {
            LocalTimeConversions.toString("not a LocalTime", null);
            fail("Expected ClassCastException when passing a non-LocalTime object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}
