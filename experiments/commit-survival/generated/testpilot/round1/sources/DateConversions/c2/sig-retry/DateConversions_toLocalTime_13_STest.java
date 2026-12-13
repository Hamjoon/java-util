package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Time;
import java.time.LocalTime;

public class DateConversions_toLocalTime_13_STest {

    @Test
    public void testToLocalTime() {
        // 1) Conversion from java.sql.Time – use a Converter mock because java.sql.Time.toInstant() is unsupported.
        Time sqlTime = Time.valueOf("15:30:45");
        LocalTime expectedFromSqlTime = LocalTime.of(15, 30, 45);

        // 2) Conversion from a String – the method should delegate to the supplied Converter.
        String timeString = "08:15:00";
        LocalTime expectedFromString = LocalTime.of(8, 15, 0);

        // Mock a Converter that knows how to turn both inputs into a LocalTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(sqlTime, LocalTime.class)).thenReturn(expectedFromSqlTime);
        Mockito.when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(expectedFromString);

        // Invoke the method under test for both inputs.
        LocalTime resultFromSqlTime = DateConversions.toLocalTime(sqlTime, mockConverter);
        LocalTime resultFromString = DateConversions.toLocalTime(timeString, mockConverter);

        // Verify the results.
        assertEquals(expectedFromSqlTime, resultFromSqlTime);
        assertEquals(expectedFromString, resultFromString);

        // Verify that the mock Converter was actually invoked for each conversion.
        Mockito.verify(mockConverter).convert(sqlTime, LocalTime.class);
        Mockito.verify(mockConverter).convert(timeString, LocalTime.class);
    }
}
