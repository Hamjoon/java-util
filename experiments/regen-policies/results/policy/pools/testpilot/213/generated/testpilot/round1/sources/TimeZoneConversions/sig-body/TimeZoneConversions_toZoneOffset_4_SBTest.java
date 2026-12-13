package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class TimeZoneConversions_toZoneOffset_4_SBTest {

    @Test
    public void testToZoneOffset() {
        // Positive offset (GMT+02:00)
        TimeZone tzPos = TimeZone.getTimeZone("GMT+02:00");
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneOffset resultPos = TimeZoneConversions.toZoneOffset(tzPos, mockConverter);
        int expectedSecondsPos = tzPos.getRawOffset() / 1000;
        assertEquals(ZoneOffset.ofTotalSeconds(expectedSecondsPos), resultPos);

        // Negative offset (GMT-05:00)
        TimeZone tzNeg = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset resultNeg = TimeZoneConversions.toZoneOffset(tzNeg, null);
        int expectedSecondsNeg = tzNeg.getRawOffset() / 1000;
        assertEquals(ZoneOffset.ofTotalSeconds(expectedSecondsNeg), resultNeg);

        // Passing a non‑TimeZone object should result in a ClassCastException
        try {
            TimeZoneConversions.toZoneOffset("not a timezone", null);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
