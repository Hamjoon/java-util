package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.ZoneOffset;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class ZoneOffsetConversions_toTimeZone_3_STest {

    @Test
    public void testToTimeZone() {
        // ----- 1. Convert a java.time.ZoneOffset instance -----
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        TimeZone tzFromOffset = ZoneOffsetConversions.toTimeZone(offset, null);
        assertNotNull("TimeZone should not be null for ZoneOffset input", tzFromOffset);
        assertEquals("GMT+05:30", tzFromOffset.getID());
        // raw offset is in milliseconds
        assertEquals(5 * 60 + 30, tzFromOffset.getRawOffset() / (1000 * 60));

        // ----- 2. Convert a positive offset string -----
        TimeZone tzFromPositiveString = ZoneOffsetConversions.toTimeZone("+02:00", null);
        assertNotNull("TimeZone should not be null for positive offset string", tzFromPositiveString);
        assertEquals("GMT+02:00", tzFromPositiveString.getID());
        assertEquals(2 * 60, tzFromPositiveString.getRawOffset() / (1000 * 60));

        // ----- 3. Convert a negative offset string -----
        TimeZone tzFromNegativeString = ZoneOffsetConversions.toTimeZone("-04:00", null);
        assertNotNull("TimeZone should not be null for negative offset string", tzFromNegativeString);
        assertEquals("GMT-04:00", tzFromNegativeString.getID());
        assertEquals(-4 * 60, tzFromNegativeString.getRawOffset() / (1000 * 60));
    }
}
