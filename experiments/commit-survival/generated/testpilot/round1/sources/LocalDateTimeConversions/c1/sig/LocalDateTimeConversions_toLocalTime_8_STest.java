package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.sql.Time;

public class LocalDateTimeConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // 1. Null input should return null
        assertNull(LocalDateTimeConversions.toLocalTime(null, null));

        // 2. java.sql.Time conversion
        Time sqlTime = Time.valueOf("12:34:56");
        LocalTime fromSqlTime = LocalDateTimeConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(12, 34, 56), fromSqlTime);

        // 3. LocalDateTime conversion
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 9, 15, 30);
        LocalTime fromLdt = LocalDateTimeConversions.toLocalTime(ldt, null);
        assertEquals(LocalTime.of(9, 15, 30), fromLdt);

        // 4. String conversion (ISO‑8601 format)
        String timeString = "23:59:59";
        LocalTime fromString = LocalDateTimeConversions.toLocalTime(timeString, null);
        assertEquals(LocalTime.of(23, 59, 59), fromString);

        // 5. Fallback to provided Converter for an unsupported type
        Object unsupported = new Object();
        LocalTime expected = LocalTime.of(1, 2, 3);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unsupported, LocalTime.class)).thenReturn(expected);

        LocalTime fromConverter = LocalDateTimeConversions.toLocalTime(unsupported, mockConverter);
        assertEquals(expected, fromConverter);
        Mockito.verify(mockConverter).convert(unsupported, LocalTime.class);
    }
}
