package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

public class ZonedDateTimeConversions_toOffsetDateTime_7_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // ----- happy path ----------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0,
                                            ZoneId.of("Europe/Paris")); // CET/CEST (+02:00 in May)
        OffsetDateTime expected = zdt.toOffsetDateTime();

        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zdt, null);
        assertEquals("The converted OffsetDateTime should match the expected value", expected, actual);

        // ----- error path ----------------------------------------------------
        Object notZoned = "I am not a ZonedDateTime";
        try {
            ZonedDateTimeConversions.toOffsetDateTime(notZoned, null);
            fail("Expected a ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // expected – verify the message mentions the source type
            assertTrue("Exception message should contain the source type",
                       e.getMessage().contains("java.lang.String"));
        }
    }
}
