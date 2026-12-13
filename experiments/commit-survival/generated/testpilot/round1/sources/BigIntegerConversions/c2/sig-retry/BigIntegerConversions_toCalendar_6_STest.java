package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toCalendar(Object, Converter)}.
 */
public class BigIntegerConversions_toCalendar_6_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch millisecond value (2021‑06‑01T00:00:00Z)
        long expectedMillis = 1622505600000L; // 2021-06-01 00:00:00 UTC
        BigInteger bigInt = BigInteger.valueOf(expectedMillis);

        // The conversion routine expects a non‑null Converter instance.
        // A plain Converter with default configuration is sufficient for this test.
        Converter converter = new Converter();

        // Act: convert the BigInteger to a Calendar
        Calendar result = BigIntegerConversions.toCalendar(bigInt, converter);

        // Assert: the Calendar represents the same instant in time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time in millis should match the BigInteger value",
                     expectedMillis, result.getTimeInMillis());

        // Additional sanity check: the Calendar fields correspond to the expected date
        // (using the default time zone – the millisecond value is absolute)
        assertEquals("Year should be 2021", 2021, result.get(Calendar.YEAR));
        assertEquals("Month should be June (Calendar months are zero‑based)", Calendar.JUNE, result.get(Calendar.MONTH));
        assertEquals("Day of month should be 1", 1, result.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day should be 0", 0, result.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should be 0", 0, result.get(Calendar.MINUTE));
        assertEquals("Second should be 0", 0, result.get(Calendar.SECOND));
    }
}
