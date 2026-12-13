package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * Tests for {@link Converter#convertToDate(Object)}.
 */
public class Converter_convertToDate_15_STest {

    @Test
    public void testConvertToDateValidInputs() throws Exception {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToDate(null));

        // 2. Passing a java.util.Date should return the same instance (or an equal one)
        Date now = new Date();
        Date resultDate = Converter.convertToDate(now);
        assertNotNull("Date instance should not be null", resultDate);
        assertEquals("Date instance should be equal to the original", now.getTime(), resultDate.getTime());

        // 3. Passing a java.sql.Timestamp should be converted to a java.util.Date with same epoch ms
        Timestamp ts = new Timestamp(1_600_000_000_000L); // some arbitrary epoch ms
        Date tsConverted = Converter.convertToDate(ts);
        assertNotNull("Timestamp conversion should not be null", tsConverted);
        assertEquals("Timestamp should be converted to Date with same ms", ts.getTime(), tsConverted.getTime());

        // 4. Passing a Long (epoch milliseconds) should be converted to a Date
        Long epochMs = 1_234_567_890L;
        Date longConverted = Converter.convertToDate(epochMs);
        assertNotNull("Long conversion should not be null", longConverted);
        assertEquals("Long epoch ms should be converted correctly", epochMs.longValue(), longConverted.getTime());

        // 5. Passing a String in ISO‑like format should be parsed correctly.
        // Using a format that the Cedar Converter recognises (yyyy-MM-dd)
        String dateString = "2020-01-02";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date expected = sdf.parse(dateString);
        Date stringConverted = Converter.convertToDate(dateString);
        assertNotNull("String conversion should not be null", stringConverted);
        assertEquals("String date should be parsed to the correct epoch ms", expected.getTime(), stringConverted.getTime());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToDateUnsupportedTypeThrows() {
        // 6. Passing an unsupported type (e.g., Boolean) should throw IllegalArgumentException
        Converter.convertToDate(Boolean.TRUE);
    }
}
