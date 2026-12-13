package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Time;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocalTime_25_STest {

    @Test
    public void testToLocalTime() {
        // -------------------------------------------------
        // 1. Map representation – should be converted to LocalTime
        // -------------------------------------------------
        LocalTime original = LocalTime.of(13, 45, 30);
        Map<String, Object> map = new HashMap<>();
        map.put("hour",   original.getHour());
        map.put("minute", original.getMinute());
        map.put("second", original.getSecond());

        LocalTime resultFromMap = MapConversions.toLocalTime(map, null);
        assertEquals("Map should be converted to the correct LocalTime", original, resultFromMap);

        // -------------------------------------------------
        // 2. String representation – should be parsed correctly
        // -------------------------------------------------
        String timeString = "10:20:30";
        LocalTime expectedFromString = LocalTime.of(10, 20, 30);
        LocalTime resultFromString = MapConversions.toLocalTime(timeString, null);
        assertEquals("String should be parsed to the correct LocalTime", expectedFromString, resultFromString);

        // -------------------------------------------------
        // 3. java.sql.Time – should be converted to the same LocalTime
        // -------------------------------------------------
        Time sqlTime = Time.valueOf("23:59:59");
        LocalTime expectedFromSqlTime = LocalTime.of(23, 59, 59);
        LocalTime resultFromSqlTime = MapConversions.toLocalTime(sqlTime, null);
        assertEquals("java.sql.Time should be converted to the correct LocalTime", expectedFromSqlTime, resultFromSqlTime);

        // -------------------------------------------------
        // 4. Using a mock Converter – ensure the method delegates when needed
        // -------------------------------------------------
        // Create a mock Converter that simply returns a fixed LocalTime for any conversion request.
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime mockResult = LocalTime.of(9, 15, 0);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalTime.class))).thenReturn(mockResult);

        // Pass an object type that MapConversions does not handle directly (e.g., an Integer)
        // to force it to use the provided Converter.
        Integer unsupported = 12345;
        LocalTime resultFromConverter = MapConversions.toLocalTime(unsupported, mockConverter);
        assertEquals("When the input type is unsupported, the provided Converter should be used", mockResult, resultFromConverter);
    }
}
