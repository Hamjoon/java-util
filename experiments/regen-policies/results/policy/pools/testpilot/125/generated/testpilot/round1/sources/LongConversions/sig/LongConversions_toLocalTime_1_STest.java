package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

/**
 * Tests for {@link LongConversions#toLocalTime(Object, Converter)}.
 */
public class LongConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // 0 milliseconds since epoch should map to midnight (00:00) in the default conversion logic.
        LocalTime midnight = LongConversions.toLocalTime(0L, null);
        assertEquals("Conversion of 0L should yield MIDNIGHT", LocalTime.MIDNIGHT, midnight);

        // 12 hours expressed in milliseconds should map to 12:00 (noon).
        long twelveHoursInMillis = 12L * 60 * 60 * 1000;
        LocalTime noon = LongConversions.toLocalTime(twelveHoursInMillis, null);
        assertEquals("Conversion of 12 hours in millis should yield NOON", LocalTime.NOON, noon);

        // 23:59:59.999 (the last millisecond of the day) should map correctly.
        long lastMillisecond = (23L * 60 * 60 + 59L * 60 + 59L) * 1000 + 999;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_000_000);
        LocalTime actual = LongConversions.toLocalTime(lastMillisecond, null);
        assertEquals("Conversion of the last millisecond of the day should be 23:59:59.999",
                     expected, actual);
    }
}
