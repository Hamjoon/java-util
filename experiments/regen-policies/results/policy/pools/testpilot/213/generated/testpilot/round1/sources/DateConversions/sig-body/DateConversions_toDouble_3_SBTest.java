package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

// com.cedarsoftware.util.convert.DateConversions
// static double toDouble(Object from, Converter converter)
// static double toDouble(Object from, Converter converter) {
//         Date date = (Date) from;
//         return date.getTime() / 1000.0;
//     }
public class DateConversions_toDouble_3_SBTest {

    @Test
    public void testToDouble() {
        // Verify correct conversion from Date to seconds as double
        long millis = 1622548800123L; // a known epoch millisecond value
        Date date = new Date(millis);
        double result = DateConversions.toDouble(date, null);
        double expected = millis / 1000.0;
        assertEquals("Date should be converted to seconds correctly", expected, result, 1e-9);

        // Verify that a non‑Date argument causes a ClassCastException
        try {
            DateConversions.toDouble("not a date", null);
            fail("Expected ClassCastException when passing a non‑Date object");
        } catch (ClassCastException e) {
            // Expected path
        }
    }
}
