package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class LocalTimeConversions_toString_9_SBTest {

    @Test
    public void testToString() {
        // Normal conversion with nanoseconds (should be trimmed to milliseconds)
        LocalTime timeWithNanos = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        String resultWithNanos = LocalTimeConversions.toString(timeWithNanos, null);
        assertEquals("13:45:30.123", resultWithNanos);

        // Conversion without seconds or nanoseconds
        LocalTime timeSimple = LocalTime.of(9, 5);
        String resultSimple = LocalTimeConversions.toString(timeSimple, null);
        assertEquals("09:05", resultSimple);

        // Passing an object that is not a LocalTime should cause a ClassCastException
        try {
            LocalTimeConversions.toString("not a time", null);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Passing null should cause a NullPointerException when the method tries to call format()
        try {
            LocalTimeConversions.toString(null, null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
