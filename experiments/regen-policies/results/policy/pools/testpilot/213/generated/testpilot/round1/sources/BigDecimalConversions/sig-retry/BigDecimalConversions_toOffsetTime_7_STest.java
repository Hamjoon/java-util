package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.OffsetTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link BigDecimalConversions#toOffsetTime(Object, Object)}.
 *
 * The original test attempted to pass a {@link String} which caused a
 * {@code ClassCastException} because the implementation expects a {@link BigDecimal}
 * source value. This fixed version supplies a {@code BigDecimal} that represents the
 * number of seconds since midnight (the format used by the conversion method) and
 * verifies the resulting {@link OffsetTime}.
 */
public class BigDecimalConversions_toOffsetTime_7_STest {

    @Test
    public void testToOffsetTime_FromBigDecimal() {
        // 12:34:56 corresponds to 12*3600 + 34*60 + 56 = 45296 seconds since midnight
        BigDecimal secondsSinceMidnight = new BigDecimal(45296);

        OffsetTime expected = OffsetTime.of(
                LocalTime.of(12, 34, 56),
                ZoneOffset.UTC);   // conversion uses UTC when no offset information is present

        OffsetTime actual = BigDecimalConversions.toOffsetTime(secondsSinceMidnight, null);
        assertEquals("BigDecimal should be converted to the correct OffsetTime (UTC)", expected, actual);
    }

    @Test
    public void testToOffsetTime_NullInput() {
        // A null source must result in a null output
        assertNull("Null input should result in null output",
                BigDecimalConversions.toOffsetTime(null, null));
    }
}
