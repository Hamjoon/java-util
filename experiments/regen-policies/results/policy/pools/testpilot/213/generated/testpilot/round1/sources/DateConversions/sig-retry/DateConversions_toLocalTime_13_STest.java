package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Time;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class DateConversions_toLocalTime_13_STest {

    @Test
    public void testToLocalTime() {
        // 1. Conversion of a java.sql.Time should be delegated to the supplied Converter.
        //    The library's default implementation cannot handle java.sql.Time because
        //    Time.toInstant() throws UnsupportedOperationException, so we mock the
        //    Converter to provide the expected result.
        Time sqlTime = Time.valueOf("23:59:01");
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime expectedFromSql = LocalTime.of(23, 59, 1);
        Mockito.when(mockConverter.convert(Mockito.eq(sqlTime), Mockito.eq(LocalTime.class)))
               .thenReturn(expectedFromSql);

        LocalTime fromSqlTime = DateConversions.toLocalTime(sqlTime, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter for java.sql.Time",
                   expectedFromSql, fromSqlTime);

        // 2. Conversion of an unknown type should also be delegated to the supplied Converter.
        Object unknown = new Object();
        LocalTime expectedFromUnknown = LocalTime.of(9, 15);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(LocalTime.class)))
               .thenReturn(expectedFromUnknown);

        LocalTime fromConverter = DateConversions.toLocalTime(unknown, mockConverter);
        assertSame("Result should be the exact instance returned by the mock Converter for unknown type",
                   expectedFromUnknown, fromConverter);
    }
}
