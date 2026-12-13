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
        // ----- Successful parse -------------------------------------------------
        SafeSimpleDateFormat safeFmt = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String goodInput = "2023-08-15 13:45:30";
        ParsePosition goodPos = new ParsePosition(0);

        Date safeResult = safeFmt.parse(goodInput, goodPos);

        // Verify result matches a standard SimpleDateFormat parsing
        SimpleDateFormat refFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        refFmt.setLenient(false);
        Date expected = refFmt.parse(goodInput);

        assertEquals("Parsed date should match reference SimpleDateFormat", expected, safeResult);
        assertEquals("ParsePosition index should be advanced to end of string",
                goodInput.length(), goodPos.getIndex());

        // ----- Unsuccessful parse ------------------------------------------------
        String badInput = "not-a-date";
        ParsePosition badPos = new ParsePosition(0);

        Date badResult = safeFmt.parse(badInput, badPos);

        assertNull("Parsing an invalid string should return null", badResult);
        // When parsing fails, the error index is set to the index where the failure occurred (0 here)
        assertEquals("Error index should be set to the point of failure", 0, badPos.getErrorIndex());
        // Index should remain unchanged on failure
        assertEquals("ParsePosition index should remain unchanged on failure", 0, badPos.getIndex());
    }
}
