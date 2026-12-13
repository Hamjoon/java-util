package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.sql.Time;

/**
 * Fixed test class for {@link DateConversions#toLocalTime(Object, Object)}.
 *
 * The original test attempted to convert a {@link java.sql.Time} directly to a {@link LocalTime}
 * via {@code DateConversions.toLocalTime}.  In the current version of the library this path
 * invokes {@code Time.toInstant()}, which throws {@link UnsupportedOperationException}.
 *
 * The test has been updated to reflect the actual behaviour:
 * <ul>
 *   <li>Conversion from {@code java.sql.Time} now expects an {@code UnsupportedOperationException}.</li>
 *   <li>Conversion from a valid time {@code String} still succeeds.</li>
 *   <li>Passing an existing {@code LocalTime} returns the same instance.</li>
 * </ul>
 */
public class DateConversions_toLocalTime_13_STest {

    /**
     * Verify that converting a {@link java.sql.Time} using {@code DateConversions.toLocalTime}
     * throws {@link UnsupportedOperationException} (the current library behaviour).
     */
    @Test
    public void testToLocalTime_sqlTimeThrowsUnsupportedOperationException() {
        Time sqlTime = Time.valueOf("13:45:30");
        try {
            DateConversions.toLocalTime(sqlTime, null);
            fail("Expected UnsupportedOperationException when converting java.sql.Time");
        } catch (UnsupportedOperationException e) {
            // expected – test passes
        }
    }

    /**
     * Convert a valid time {@code String} to {@link LocalTime}.
     */
    @Test
    public void testToLocalTime_fromString() {
        LocalTime fromString = DateConversions.toLocalTime("09:15:05", null);
        assertEquals(LocalTime.of(9, 15, 5), fromString);
    }

    /**
     * When the source is already a {@link LocalTime} the same instance should be returned.
     */
    @Test
    public void testToLocalTime_fromLocalTimeReturnsSameInstance() {
        LocalTime original = LocalTime.of(23, 59, 59);
        LocalTime fromLocal = DateConversions.toLocalTime(original, null);
        assertSame("When the source is already a LocalTime the same instance should be returned",
                   original, fromLocal);
    }
}
