package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

public class StringConversions_toOffsetTime_37_SBTest {

    @Test
    public void testToOffsetTime() {
        // -------------------------------------------------
        // 1. Direct ISO_OFFSET_TIME parsing succeeds
        // -------------------------------------------------
        String isoOffsetTime = "12:34:56+02:00";
        Converter dummyConverter = Mockito.mock(Converter.class);
        OffsetTime result = StringConversions.toOffsetTime(isoOffsetTime, dummyConverter);
        OffsetTime expected = OffsetTime.parse(isoOffsetTime, DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals("Direct ISO_OFFSET_TIME parsing should return the correct OffsetTime", expected, result);

        // -------------------------------------------------
        // 2. Fallback to toOffsetDateTime works for a full datetime string
        // -------------------------------------------------
        String isoOffsetDateTime = "2023-08-15T12:34:56+02:00";
        OffsetTime fallbackResult = StringConversions.toOffsetTime(isoOffsetDateTime, dummyConverter);
        OffsetDateTime dateTime = OffsetDateTime.parse(isoOffsetDateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        OffsetTime expectedFromDateTime = dateTime.toOffsetTime();
        assertEquals("Fallback conversion from OffsetDateTime should yield the same time component",
                     expectedFromDateTime, fallbackResult);

        // -------------------------------------------------
        // 3. Invalid string should throw IllegalArgumentException
        // -------------------------------------------------
        String badString = "not-a-time";
        try {
            StringConversions.toOffsetTime(badString, dummyConverter);
            fail("Expected IllegalArgumentException for an unparsable string");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original string",
                       e.getMessage().contains(badString));
        }
    }
}
