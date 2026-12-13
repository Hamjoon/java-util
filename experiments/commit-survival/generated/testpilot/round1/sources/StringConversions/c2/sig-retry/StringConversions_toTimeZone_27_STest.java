package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link StringConversions#toTimeZone(Object, Converter)}.
 *
 * The original test attempted to pass a {@link TimeZone} instance directly to the
 * conversion method.  The current implementation of {@code toTimeZone} expects a
 * {@code String} (or a {@code Number}) and casts the incoming value to {@code String}
 * without an {@code instanceof} check, which caused a {@code ClassCastException}
 * when a {@code TimeZone} object was supplied.  The test has been updated to pass
 * the zone ID {@code String} instead and to verify the result by comparing IDs.
 */
public class StringConversions_toTimeZone_27_STest {

    @Test
    public void testToTimeZone() {
        // Arrange – a mock Converter (no behavior needed for these cases)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull("Null input must produce null",
                StringConversions.toTimeZone(null, mockConverter));

        // 2. Input already a TimeZone ID string should be converted to the same zone.
        //    The original test used a TimeZone instance which caused a ClassCastException.
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        TimeZone resultNy = StringConversions.toTimeZone(ny.getID(), mockConverter);
        assertNotNull("Result for a valid zone ID must not be null", resultNy);
        assertEquals("TimeZone ID should match the input ID",
                ny.getID(), resultNy.getID());

        // 3. Valid zone ID string should be converted to the correct TimeZone
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone resultUtc = StringConversions.toTimeZone("UTC", mockConverter);
        assertNotNull("Result for \"UTC\" must not be null", resultUtc);
        assertEquals("String \"UTC\" must convert to UTC TimeZone",
                utc.getID(), resultUtc.getID());

        // 4. Invalid zone ID string should fall back to GMT (the behaviour of TimeZone.getTimeZone)
        TimeZone fallback = TimeZone.getTimeZone("GMT");
        TimeZone resultInvalid = StringConversions.toTimeZone("Invalid/Zone", mockConverter);
        assertNotNull("Result must not be null for unknown zone strings", resultInvalid);
        assertEquals("Unknown zone strings should resolve to GMT",
                fallback.getID(), resultInvalid.getID());

        // 5. Numeric offset (e.g., Integer) – the implementation treats numbers as hour offsets.
        //    For an offset of 0 we expect GMT.
        TimeZone zeroOffset = StringConversions.toTimeZone(Integer.valueOf(0), mockConverter);
        assertNotNull("Zero numeric offset must produce a TimeZone", zeroOffset);
        assertEquals("Zero offset should resolve to GMT", "GMT", zeroOffset.getID());

        // 6. Positive hour offset (e.g., 2) should produce a zone with the appropriate raw offset.
        TimeZone plusTwo = StringConversions.toTimeZone(Integer.valueOf(2), mockConverter);
        assertNotNull("Positive numeric offset must produce a TimeZone", plusTwo);
        assertEquals("Offset of +2 hours must be 7200000 ms",
                2 * 60 * 60 * 1000, plusTwo.getRawOffset());
    }
}
