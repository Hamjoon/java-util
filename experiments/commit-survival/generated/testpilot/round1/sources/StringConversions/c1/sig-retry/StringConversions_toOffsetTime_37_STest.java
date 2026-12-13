package com.cedarsoftware.util.convert;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toOffsetTime_37_STest {

    /**
     * Verify that a {@code null} source value causes an {@link IllegalArgumentException}
     * (the current behaviour of {@link StringConversions#toOffsetTime(Object, Converter)}).
     */
    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_NullInput_ThrowsException() {
        // The method is expected to reject null input rather than returning null.
        StringConversions.toOffsetTime(null, null);
    }

    /**
     * Verify that a correctly formatted string is parsed into the expected {@link OffsetTime}.
     */
    @Test
    public void testToOffsetTime_FromString() {
        String timeStr = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));

        OffsetTime actual = StringConversions.toOffsetTime(timeStr, null);
        assertEquals("String should be converted to the expected OffsetTime", expected, actual);
    }

    /**
     * Verify that an {@link OffsetTime} instance passed to the conversion method is returned unchanged.
     */
    @Test
    public void testToOffsetTime_FromOffsetTime() {
        OffsetTime now = OffsetTime.now();

        OffsetTime actual = StringConversions.toOffsetTime(now, null);
        assertEquals("OffsetTime input should be returned unchanged (equal)", now, actual);
    }
}
