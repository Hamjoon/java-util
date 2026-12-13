package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class OffsetTimeConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        // Expected ISO‑8601 representation (the same formatter used inside the method)
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);

        // Act: invoke the static conversion method (converter argument is unused, pass null)
        String result = OffsetTimeConversions.toString(offsetTime, (Converter) null);

        // Assert: the result matches the expected ISO string
        assertEquals("The formatted string should match ISO_OFFSET_TIME format", expected, result);

        // Additional sanity check: ensure that a different offset yields a different string
        OffsetTime differentOffset = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHours(-5));
        String differentExpected = differentOffset.format(DateTimeFormatter.ISO_OFFSET_TIME);
        String differentResult = OffsetTimeConversions.toString(differentOffset, (Converter) null);
        assertEquals("Different offset should produce a different formatted string", differentExpected, differentResult);
        assertNotEquals("Strings with different offsets must not be equal", expected, differentResult);
    }
}
