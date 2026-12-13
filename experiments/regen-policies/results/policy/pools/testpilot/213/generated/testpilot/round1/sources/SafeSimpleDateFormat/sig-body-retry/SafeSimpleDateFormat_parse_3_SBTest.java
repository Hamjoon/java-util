package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests the {@link SafeSimpleDateFormat#parse(String, ParsePosition)} method.
 */
public class SafeSimpleDateFormat_parse_3_SBTest {

    @Test
    public void testParse() throws Exception {
        // Arrange – a thread‑safe formatter for the ISO‑like pattern
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Ensure non‑lenient parsing to match the expectations of the test
        safeFmt.setLenient(false);

        // ---- Successful parse -------------------------------------------------
        String goodInput = "2023-07-15";
        ParsePosition goodPos = new ParsePosition(0);
        Date safeDate = safeFmt.parse(goodInput, goodPos);

        // Expected result using the standard SimpleDateFormat
        SimpleDateFormat stdFmt = new SimpleDateFormat("yyyy-MM-dd");
        stdFmt.setLenient(false);
        Date expectedDate = stdFmt.parse(goodInput);

        // Verify the date values are identical
        assertNotNull("SafeSimpleDateFormat should return a non‑null Date for valid input", safeDate);
        assertEquals("Parsed Date value differs from standard SimpleDateFormat",
                expectedDate.getTime(), safeDate.getTime());

        // Verify the ParsePosition has been advanced to the end of the string
        assertEquals("ParsePosition index should point after the parsed text",
                goodInput.length(), goodPos.getIndex());
        assertEquals("ParsePosition error index should remain -1 on success", -1, goodPos.getErrorIndex());

        // ---- Unsuccessful parse -----------------------------------------------
        String badInput = "2023-99-99"; // invalid month and day
        ParsePosition badPos = new ParsePosition(0);
        Date badDate = safeFmt.parse(badInput, badPos);

        // Verify that parsing failed and returned null
        assertNull("SafeSimpleDateFormat should return null for invalid input", badDate);

        // Verify that an error index was recorded (any non‑negative value indicates failure)
        assertThat("ParsePosition error index should be set on failure", badPos.getErrorIndex(),
                Matchers.greaterThanOrEqualTo(0));
        // The index should remain at the point where parsing stopped (still 0 for this case)
        assertEquals("ParsePosition index should not advance on failure", 0, badPos.getIndex());
    }
}
