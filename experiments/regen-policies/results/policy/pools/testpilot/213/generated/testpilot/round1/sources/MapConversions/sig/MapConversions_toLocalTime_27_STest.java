package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Time;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class MapConversions_toLocalTime_27_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter that should never be invoked for the cases we test
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is already a LocalTime – should be returned unchanged
        LocalTime now = LocalTime.now();
        assertSame("LocalTime instance should be returned as‑is", now,
                MapConversions.toLocalTime(now, converter));

        // 2. Input is a java.sql.Time – should be converted via toLocalTime()
        Time sqlTime = Time.valueOf("13:45:20");
        LocalTime expectedFromSql = sqlTime.toLocalTime();
        assertEquals("java.sql.Time should be converted to matching LocalTime",
                expectedFromSql, MapConversions.toLocalTime(sqlTime, converter));

        // 3. Input is a String – should be parsed with LocalTime.parse()
        String timeString = "09:15:30";
        LocalTime expectedFromString = LocalTime.parse(timeString);
        assertEquals("String should be parsed into the correct LocalTime",
                expectedFromString, MapConversions.toLocalTime(timeString, converter));

        // Verify that the mock Converter was never used – all conversions were handled internally
        Mockito.verifyNoMoreInteractions(converter);
    }
}
