package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Time;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class DateConversions_toLocalTime_13_STest {

    @Test
    public void testToLocalTime() {
        // 1. Direct conversion from java.sql.Time (should produce the same LocalTime)
        Time sqlTime = Time.valueOf("23:59:01");
        LocalTime fromSqlTime = DateConversions.toLocalTime(sqlTime, null);
        assertEquals(LocalTime.of(23, 59, 1), fromSqlTime);

        // 2. Conversion of an unknown type should be delegated to the supplied Converter
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime expected = LocalTime.of(9, 15);
        // The library's Converter contract is <T> T convert(Object from, Class<T> to);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(LocalTime.class)))
               .thenReturn(expected);

        LocalTime fromConverter = DateConversions.toLocalTime(unknown, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter", expected, fromConverter);
    }
}
