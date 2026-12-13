package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_13_SDTest {

    @Test
    public void testConvertToTimestamp() {
        // a known timestamp (local date‑time, no zone)
        Timestamp expected = Timestamp.valueOf("2023-01-01 12:34:56.789");

        // 1. Passing a Timestamp should return an equal Timestamp
        assertEquals(expected, Converter.convertToTimestamp(expected));

        // 2. Passing a java.util.Date should be converted to the same instant
        Date date = new Date(expected.getTime());
        Timestamp fromDate = Converter.convertToTimestamp(date);
        assertEquals(expected, fromDate);

        // 3. Passing a java.time.LocalDateTime should be converted correctly
        LocalDateTime ldt = expected.toLocalDateTime();
        Timestamp fromLdt = Converter.convertToTimestamp(ldt);
        assertEquals(expected, fromLdt);

        // 4. Passing a String representation should be parsed to the same Timestamp
        Timestamp fromString = Converter.convertToTimestamp("2023-01-01 12:34:56.789");
        assertEquals(expected, fromString);

        // 5. Passing a Long (epoch milliseconds) should be converted to the same Timestamp
        Timestamp fromLong = Converter.convertToTimestamp(expected.getTime());
        assertEquals(expected, fromLong);

        // 6. Passing null should return null
        assertNull(Converter.convertToTimestamp(null));
    }
}
