package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.TimeZone;

public class ZoneOffsetConversions_toTimeZone_3_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // UTC should map to plain "GMT"
        ZoneOffset utc = ZoneOffset.UTC;
        TimeZone tzUtc = ZoneOffsetConversions.toTimeZone(utc, converter);
        assertEquals("GMT", tzUtc.getID());

        // Positive offset (+02:00) should map to "GMT+02:00"
        ZoneOffset plusTwo = ZoneOffset.ofHours(2);
        TimeZone tzPlus = ZoneOffsetConversions.toTimeZone(plusTwo, converter);
        assertEquals("GMT+02:00", tzPlus.getID());

        // Negative offset (-05:30) should map to "GMT-05:30"
        ZoneOffset minusFiveThirty = ZoneOffset.ofHoursMinutes(-5, -30);
        TimeZone tzMinus = ZoneOffsetConversions.toTimeZone(minusFiveThirty, converter);
        assertEquals("GMT-05:30", tzMinus.getID());
    }
}
