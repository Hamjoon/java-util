package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toOffsetTime_14_SBTest {

    @Test
    public void testToOffsetTime() {
        // ----- Happy path: proper OffsetDateTime conversion -----
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // date
                15, 30, 45, 123_456_789,   // time with nanoseconds
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected result is simply the time part with the same offset
        OffsetTime expected = odt.toOffsetTime();

        // The method under test does not use the Converter, so we can pass null
        OffsetTime actual = OffsetDateTimeConversions.toOffsetTime(odt, (Converter) null);

        assertEquals("The converted OffsetTime should match the expected value", expected, actual);

        // ----- Negative path: passing an incompatible type should throw ClassCastException -----
        Object notAnOffsetDateTime = "2023-05-10T15:30:45+02:30";

        try {
            OffsetDateTimeConversions.toOffsetTime(notAnOffsetDateTime, (Converter) null);
            fail("Expected ClassCastException when passing a non-OffsetDateTime object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertTrue(e.getMessage().contains("java.time.OffsetDateTime"));
        }
    }
}
