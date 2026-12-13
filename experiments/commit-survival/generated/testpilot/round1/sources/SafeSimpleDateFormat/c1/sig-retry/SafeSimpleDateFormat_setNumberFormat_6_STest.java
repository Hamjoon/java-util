package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.NumberFormat;
import java.text.DecimalFormat;

/**
 * Tests the {@code setNumberFormat(NumberFormat)} method of {@link SafeSimpleDateFormat}.
 * The test verifies that the supplied {@link NumberFormat} instance is used when the
 * formatter formats a {@link Number}.  The original test looked for a private field,
 * but {@code SafeSimpleDateFormat} does not store the {@code NumberFormat} in a
 * directly‑accessible field.  Instead we validate the observable behaviour:
 * after calling {@code setNumberFormat} the formatter should produce output that
 * matches the custom {@code NumberFormat}.
 */
public class SafeSimpleDateFormat_setNumberFormat_6_STest {

    @Test
    public void testSetNumberFormatIsUsedWhenFormattingNumbers() {
        // Arrange: a SafeSimpleDateFormat with any date pattern (the pattern is irrelevant for numbers)
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Create a custom NumberFormat that formats numbers with grouping and two decimal places
        NumberFormat customFormat = new DecimalFormat("#,##0.00");

        // Act: install the custom NumberFormat
        sdf.setNumberFormat(customFormat);

        // Act: format a number using the SafeSimpleDateFormat
        String formatted = sdf.format(12345.6);

        // Assert: the result must match the custom NumberFormat's output
        assertEquals("12,345.60", formatted);
    }
}
