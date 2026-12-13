package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // Create a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneOffset.UTC);
        // Expected epoch milliseconds
        long expected = zdt.toInstant().toEpochMilli();

        // Call the method under test (converter is not needed for ZonedDateTime)
        long actual = ZonedDateTimeConversions.toLong(zdt, (Converter) null);

        // Verify the conversion matches the expected epoch milliseconds
        assertEquals("ZonedDateTime should be converted to its epoch milli representation",
                     expected, actual);
    }
}
