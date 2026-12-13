package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

public class BigDecimalConversions_toOffsetTime_7_STest {

    @Test
    public void testToOffsetTime() {
        // Test conversion from a well‑formed ISO‑8601 offset‑time string
        String timeString = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.of(LocalTime.of(12, 34, 56), ZoneOffset.ofHours(2));

        OffsetTime actual = BigDecimalConversions.toOffsetTime(timeString, null);
        assertEquals("String should be parsed into the correct OffsetTime", expected, actual);

        // Test that a null source returns null (no conversion should be performed)
        assertNull("Null input should result in null output", BigDecimalConversions.toOffsetTime(null, null));
    }
}
