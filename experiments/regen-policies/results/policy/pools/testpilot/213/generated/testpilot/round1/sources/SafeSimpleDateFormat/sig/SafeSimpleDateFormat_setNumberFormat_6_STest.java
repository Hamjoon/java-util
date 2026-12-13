package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests the {@code setNumberFormat(NumberFormat)} method of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_STest {

    @Test
    public void testSetNumberFormat() {
        // Arrange: create a SafeSimpleDateFormat with a pattern that includes milliseconds.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Use a date with a non‑zero, single‑digit millisecond value to expose padding differences.
        Date date = new Date(5L); // 5 milliseconds after the epoch

        // Act & Assert: default formatting should pad milliseconds to three digits.
        String defaultFormatted = sdf.format(date);
        assertEquals("1970-01-01 00:00:00.005", defaultFormatted);

        // Change the NumberFormat to a non‑padding format.
        NumberFormat noPadFormat = new DecimalFormat("#");
        sdf.setNumberFormat(noPadFormat);

        // The same date should now be formatted without the leading zeros.
        String customFormatted = sdf.format(date);
        assertEquals("1970-01-01 00:00:00.5", customFormatted);
    }
}
