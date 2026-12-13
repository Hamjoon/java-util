package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import java.text.ParsePosition;
import java.util.Date;
import java.text.SimpleDateFormat;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_parse_3_SBTest {

    @Test
    public void testParse() throws Exception {
        // Arrange – a thread‑safe formatter for the ISO‑like pattern
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // -----------------------------------------------------------------
        // 1. Successful parse
        // -----------------------------------------------------------------
        String good = "2023-07-15";
        ParsePosition posGood = new ParsePosition(0);
        Date result = sdf.parse(good, posGood);

        // Verify a non‑null Date is returned
        assertNotNull("Date should be parsed successfully", result);

        // Verify the ParsePosition index has moved to the end of the string
        assertEquals("ParsePosition index should be at end of input after success",
                good.length(), posGood.getIndex());

        // Verify the parsed value matches what a plain SimpleDateFormat would produce
        SimpleDateFormat reference = new SimpleDateFormat("yyyy-MM-dd");
        reference.setLenient(false);
        Date expected = reference.parse(good);
        assertEquals("Parsed date should match reference formatter", expected, result);

        // -----------------------------------------------------------------
        // 2. Unsuccessful parse – malformed input
        // -----------------------------------------------------------------
        String bad = "2023/07/15"; // wrong separator
        ParsePosition posBad = new ParsePosition(0);
        Date badResult = sdf.parse(bad, posBad);

        // Parsing should fail and return null
        assertNull("Parsing malformed date should return null", badResult);

        // The error index should be set to the point of failure (the first bad character)
        // In this case the '/' at index 4 is unexpected for the pattern.
        assertEquals("ParsePosition error index should point to first mismatch",
                4, posBad.getErrorIndex());
    }
}
