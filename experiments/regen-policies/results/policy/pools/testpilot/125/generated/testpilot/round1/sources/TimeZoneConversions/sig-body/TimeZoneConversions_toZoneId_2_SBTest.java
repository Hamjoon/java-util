package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import java.time.ZoneId;
import org.mockito.Mockito;

public class TimeZoneConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // ----- happy path: a proper TimeZone instance -----
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId expected = tz.toZoneId();

        // Converter is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId actual = TimeZoneConversions.toZoneId(tz, mockConverter);

        assertEquals("The ZoneId returned should match the TimeZone's ZoneId", expected, actual);

        // ----- error path: an object that is not a TimeZone -----
        Object notATimeZone = new Object();
        try {
            TimeZoneConversions.toZoneId(notATimeZone, mockConverter);
            fail("Expected a ClassCastException when the input object is not a TimeZone");
        } catch (ClassCastException e) {
            // Expected exception – test passes.
        }
    }
}
