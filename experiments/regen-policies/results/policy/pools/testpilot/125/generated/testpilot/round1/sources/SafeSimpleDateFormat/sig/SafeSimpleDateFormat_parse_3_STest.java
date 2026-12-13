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
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String goodInput = "2023-08-15 13:45:30";
        ParsePosition goodPos = new ParsePosition(0);
        Date goodDate = sdf.parse(goodInput, goodPos);

        assertNotNull("Date should be parsed successfully", goodDate);
        assertEquals("ParsePosition index should be at end of parsed text", goodInput.length(), goodPos.getIndex());

        // Verify the parsed date matches the expected components
        Calendar cal = Calendar.getInstance();
        cal.setTime(goodDate);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.AUGUST, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));

        // Unsuccessful parse – should return null and set error index
        String badInput = "not-a-date";
        ParsePosition badPos = new ParsePosition(0);
        Date badDate = sdf.parse(badInput, badPos);

        assertNull("Parsing an invalid string should return null", badDate);
        // When parsing fails, error index is set to the index where the failure occurred (0 here)
        assertEquals("Error index should be set to the point of failure", 0, badPos.getErrorIndex());
    }
}
