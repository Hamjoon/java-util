package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Time;
import java.time.LocalTime;

public class DateConversions_toLocalTime_13_STest {

    @Test
    public void testToLocalTime() {
        // 1) Direct conversion from java.sql.Time – no Converter needed.
        Time sqlTime = Time.valueOf("15:30:45");
        LocalTime resultFromSqlTime = DateConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(15, 30, 45), resultFromSqlTime);

        // 2) Conversion from a String – the method should delegate to the supplied Converter.
        String timeString = "08:15:00";
        LocalTime expectedFromString = LocalTime.of(8, 15, 0);

        // Mock a Converter that knows how to turn the String into a LocalTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(expectedFromString);

        LocalTime resultFromString = DateConversions.toLocalTime(timeString, mockConverter);
        assertEquals(expectedFromString, resultFromString);

        // Verify that the mock Converter was actually invoked.
        Mockito.verify(mockConverter).convert(timeString, LocalTime.class);
    }
}
