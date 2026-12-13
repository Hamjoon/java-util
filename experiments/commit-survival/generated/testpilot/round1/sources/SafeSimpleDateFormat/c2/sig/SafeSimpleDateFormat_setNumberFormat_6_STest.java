package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link SafeSimpleDateFormat#setNumberFormat(NumberFormat)}.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_STest {

    /**
     * Verifies that a custom {@link NumberFormat} supplied via {@code setNumberFormat}
     * is actually used when the {@link SafeSimpleDateFormat} formats numeric fields.
     * The test installs a {@code NumberFormat} that appends a distinctive marker
     * ("L") for {@code long} values (which is what SimpleDateFormat uses for year,
     * month, day, etc.). The formatted result should therefore contain that marker,
     * proving that the custom format is in effect.
     */
    @Test
    public void testSetNumberFormat() {
        // Arrange – a date with a known year value.
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 1);
        Date date = cal.getTime();

        // Custom NumberFormat that records its usage and returns a known token.
        class RecordingNumberFormat extends NumberFormat {
            private final StringBuilder log = new StringBuilder();

            @Override
            public StringBuffer format(double number, StringBuffer toAppendTo, java.text.FieldPosition pos) {
                log.append("double:");
                toAppendTo.append("D");
                return toAppendTo;
            }

            @Override
            public StringBuffer format(long number, StringBuffer toAppendTo, java.text.FieldPosition pos) {
                log.append("long:");
                toAppendTo.append("L");
                return toAppendTo;
            }

            @Override
            public Number parse(String source, ParsePosition pos) {
                return null; // parsing not needed for this test
            }

            String getLog() {
                return log.toString();
            }
        }

        RecordingNumberFormat customFormat = new RecordingNumberFormat();

        // Act – install the custom NumberFormat and format the date.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy");
        sdf.setNumberFormat(customFormat);
        String result = sdf.format(date);

        // Assert – the result should contain the token from the custom format,
        // and the custom format should have been invoked for a long value.
        assertEquals("L", result);
        assertEquals("long:", customFormat.getLog());
    }
}
