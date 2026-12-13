package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParsePosition;
import java.util.Calendar;
import java.util.Date;

public class SafeSimpleDateFormat_parse_3_STest {

    @Test
    public void testParse() {
        // Successful parse
        SafeSimpleDateFormat formatter = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        ParsePosition successPos = new ParsePosition(0);
        Date parsedDate = formatter.parse("2023-08-15 13:45:30", successPos);

        assertNotNull("Date should be parsed successfully", parsedDate);
        // The pattern length is 19 characters, so the index should be advanced to 19
        assertEquals("ParsePosition index should point after the parsed text", 19, successPos.getIndex());

        // Verify the parsed date matches the expected components
        Calendar cal = Calendar.getInstance();
        cal.setTime(parsedDate);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.AUGUST, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));

        // Unsuccessful parse – input does not match the pattern
        ParsePosition failPos = new ParsePosition(0);
        Date failedDate = formatter.parse("not-a-date", failPos);

        assertNull("Parsing should fail and return null", failedDate);
        // When parsing fails at the first character, error index should be set to 0
        assertEquals("Error index should be set to the position where parsing failed", 0, failPos.getErrorIndex());
    }
}
