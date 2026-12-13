package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.FieldPosition;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link SafeSimpleDateFormat#setNumberFormat(java.text.NumberFormat)}.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_SBTest {

    /**
     * Verifies that a custom {@link NumberFormat} supplied via {@code setNumberFormat}
     * is used by the underlying {@link java.text.SimpleDateFormat} when formatting
     * numeric fields (e.g., seconds). The custom format prefixes the numeric value
     * with an {@code 'X'} character, allowing us to detect that the format was
     * actually applied.
     */
    @Test
    public void testSetNumberFormat() {
        // Create a SafeSimpleDateFormat that formats only the seconds field.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("ss");

        // Install a NumberFormat that prefixes the number with "X".
        NumberFormat prefixFormat = new NumberFormat() {
            @Override
            public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
                return format((long) number, toAppendTo, pos);
            }

            @Override
            public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
                toAppendTo.append('X').append(number);
                return toAppendTo;
            }

            @Override
            public Number parse(String source, java.text.ParsePosition pos) {
                // Parsing is not required for this test.
                return null;
            }
        };
        sdf.setNumberFormat(prefixFormat);

        // Build a known date: 2020‑01‑01 12:34:07 (UTC)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 34, 7);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // Format the date; the seconds field should be rendered as "X7".
        String formatted = sdf.format(date);
        assertEquals("X7", formatted);
    }
}
