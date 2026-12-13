package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SafeSimpleDateFormat_parse_3_SBTest {

    @Test
    public void testParse() throws Exception {
        // ----- Successful parse -------------------------------------------------
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // make parsing strict so that invalid values are rejected
        sdf.setLenient(false);

        ParsePosition successPos = new ParsePosition(0);
        Date parsed = sdf.parse("2023-07-15", successPos);

        assertNotNull("The date should be parsed successfully", parsed);

        // Verify the parsed value matches what a standard SimpleDateFormat would produce
        SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
        verifier.setLenient(false);
        Date expected = verifier.parse("2023-07-15");
        assertEquals("Parsed date does not match expected value", expected, parsed);

        // ParsePosition should be advanced to the end of the parsed text and have no error index
        assertEquals("ParsePosition index should point after the parsed text", 10, successPos.getIndex());
        assertEquals("Error index should be -1 for a successful parse", -1, successPos.getErrorIndex());

        // ----- Unsuccessful parse ------------------------------------------------
        ParsePosition failPos = new ParsePosition(0);
        Date failed = sdf.parse("2023-13-01", failPos); // month 13 is invalid

        assertNull("Parsing an invalid date should return null", failed);
        // On failure, the error index is set to the position where parsing stopped
        assertEquals("Error index should indicate where parsing failed", 5, failPos.getErrorIndex());
        // The index remains at the start because nothing was successfully parsed
        assertEquals("ParsePosition index should remain unchanged on failure", 0, failPos.getIndex());
    }
}
