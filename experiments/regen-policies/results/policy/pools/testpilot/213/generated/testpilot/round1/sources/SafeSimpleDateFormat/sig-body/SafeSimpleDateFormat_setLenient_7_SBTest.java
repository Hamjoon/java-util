package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.ParseException;
import java.util.Date;

/**
 * Tests the {@link SafeSimpleDateFormat#setLenient(boolean)} method.
 */
public class SafeSimpleDateFormat_setLenient_7_SBTest {

    @Test
    public void testSetLenient() throws Exception {
        // Arrange: a date format that would accept an invalid day when lenient
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Act & Assert: default lenient (true) should parse "2021-02-30" to a valid Date
        Date lenientDate = sdf.parse("2021-02-30");
        // 2021-02-30 rolls over to 2021-03-02 (Feb has 28 days in 2021)
        assertEquals(2021, lenientDate.getYear() + 1900);
        assertEquals(2, lenientDate.getMonth()); // March is month index 2
        assertEquals(2, lenientDate.getDate());

        // Now make the formatter non‑lenient
        sdf.setLenient(false);

        // Parsing the same invalid string must now fail with ParseException
        try {
            sdf.parse("2021-02-30");
            fail("Expected ParseException when lenient is false");
        } catch (ParseException expected) {
            // expected exception – test passes
        }
    }
}
