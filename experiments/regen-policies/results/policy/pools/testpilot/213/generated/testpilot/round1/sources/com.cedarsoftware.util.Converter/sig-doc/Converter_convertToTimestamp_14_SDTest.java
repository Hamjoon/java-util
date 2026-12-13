package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_14_SDTest {

    @Test
    public void testConvertToTimestamp() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToTimestamp(null));

        // java.util.Date -> Timestamp
        Date now = new Date();
        Timestamp tsFromDate = Converter.convertToTimestamp(now);
        assertEquals("Date conversion failed", new Timestamp(now.getTime()), tsFromDate);

        // java.sql.Timestamp -> Timestamp (should be equal)
        Timestamp original = new Timestamp(System.currentTimeMillis());
        Timestamp tsFromTimestamp = Converter.convertToTimestamp(original);
        assertEquals("Timestamp conversion failed", original, tsFromTimestamp);

        // Long (epoch millis) -> Timestamp
        long millis = System.currentTimeMillis();
        Timestamp tsFromLong = Converter.convertToTimestamp(millis);
        assertEquals("Long conversion failed", new Timestamp(millis), tsFromLong);

        // String in Timestamp.valueOf format -> Timestamp
        String tsString = "2023-01-02 15:04:05.123";
        Timestamp expectedFromString = Timestamp.valueOf("2023-01-02 15:04:05.123");
        Timestamp tsFromString = Converter.convertToTimestamp(tsString);
        assertEquals("String conversion failed", expectedFromString, tsFromString);

        // java.time.LocalDateTime -> Timestamp
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        Timestamp expectedFromLdt = Timestamp.valueOf(ldt);
        Timestamp tsFromLdt = Converter.convertToTimestamp(ldt);
        assertEquals("LocalDateTime conversion failed", expectedFromLdt, tsFromLdt);
    }
}
