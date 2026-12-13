package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SafeSimpleDateFormat_parse_3_STest {

    @Test
    public void testParse() throws Exception {
        // Arrange – a thread‑safe formatter with a known pattern
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // ----------- Valid input scenario -----------
        String validInput = "2023-08-15 13:45:30 extra";
        ParsePosition posValid = new ParsePosition(0);
        Date parsedDate = safeFmt.parse(validInput, posValid);

        // Verify that a Date is returned and the parse position is advanced correctly
        assertNotNull("Parsed date should not be null for a valid input", parsedDate);
        assertEquals("Parse position should advance to the end of the pattern (19 chars)",
                     19, posValid.getIndex());
        assertEquals("Error index should remain -1 for successful parse",
                     -1, posValid.getErrorIndex());

        // Verify the parsed value matches what a standard SimpleDateFormat would produce
        SimpleDateFormat stdFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        stdFmt.setLenient(false);
        Date expectedDate = stdFmt.parse("2023-08-15 13:45:30");
        assertEquals("Parsed date should match the expected date", expectedDate, parsedDate);

        // ----------- Invalid input scenario -----------
        String invalidInput = "not-a-date";
        ParsePosition posInvalid = new ParsePosition(0);
        Date nullDate = safeFmt.parse(invalidInput, posInvalid);

        // Verify that parsing fails, returning null and setting an error index
        assertNull("Parsed date should be null for an invalid input", nullDate);
        assertEquals("Parse position index should remain unchanged on failure",
                     0, posInvalid.getIndex());
        assertTrue("Error index should be set (>=0) on failure",
                   posInvalid.getErrorIndex() >= 0);
    }
}
