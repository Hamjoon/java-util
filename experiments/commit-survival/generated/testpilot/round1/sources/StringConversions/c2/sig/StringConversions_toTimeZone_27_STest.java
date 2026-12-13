package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import org.mockito.Mockito;

public class StringConversions_toTimeZone_27_STest {

    @Test
    public void testToTimeZone() {
        // Arrange – a mock Converter (no behavior needed for these cases)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null", StringConversions.toTimeZone(null, mockConverter));

        // 2. Input already a TimeZone should be returned unchanged
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        assertSame("Same TimeZone instance must be returned", tz,
                StringConversions.toTimeZone(tz, mockConverter));

        // 3. Valid zone ID string should be converted to the correct TimeZone
        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertEquals("String \"UTC\" must convert to UTC TimeZone", utc.getID(),
                StringConversions.toTimeZone("UTC", mockConverter).getID());

        // 4. Invalid zone ID string should fall back to GMT (the behaviour of TimeZone.getTimeZone)
        TimeZone fallback = TimeZone.getTimeZone("GMT");
        TimeZone result = StringConversions.toTimeZone("Invalid/Zone", mockConverter);
        assertNotNull("Result must not be null for unknown zone strings", result);
        assertEquals("Unknown zone strings should resolve to GMT", fallback.getID(), result.getID());

        // 5. Numeric offset (e.g., Integer) – the implementation treats numbers as hour offsets.
        // For an offset of 0 we expect GMT.
        TimeZone zeroOffset = StringConversions.toTimeZone(Integer.valueOf(0), mockConverter);
        assertNotNull("Zero numeric offset must produce a TimeZone", zeroOffset);
        assertEquals("Zero offset should resolve to GMT", "GMT", zeroOffset.getID());

        // 6. Positive hour offset (e.g., 2) should produce a zone with the appropriate raw offset.
        TimeZone plusTwo = StringConversions.toTimeZone(Integer.valueOf(2), mockConverter);
        assertNotNull("Positive numeric offset must produce a TimeZone", plusTwo);
        assertEquals("Offset of +2 hours must be 7200000 ms", 2 * 60 * 60 * 1000, plusTwo.getRawOffset());
    }
}
