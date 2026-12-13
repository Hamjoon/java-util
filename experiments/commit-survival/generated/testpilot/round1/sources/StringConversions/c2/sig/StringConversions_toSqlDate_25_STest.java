package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Date as UtilDate;

import static org.junit.Assert.*;

public class StringConversions_toSqlDate_25_STest {

    @Test
    public void testToSqlDate() {
        // null input should return null (converter is irrelevant)
        assertNull(StringConversions.toSqlDate(null, null));

        // java.sql.Date should be returned unchanged
        Date sqlDate = new Date(123456789L);
        assertSame(sqlDate, StringConversions.toSqlDate(sqlDate, null));

        // java.util.Date should be converted to java.sql.Date with same epoch millis
        UtilDate utilDate = new UtilDate(987654321L);
        Date expectedFromUtil = new Date(utilDate.getTime());
        assertEquals(expectedFromUtil, StringConversions.toSqlDate(utilDate, null));

        // Number (Long) should be interpreted as epoch millis
        Long millis = 1609459200000L; // 2021‑01‑01
        Date expectedFromNumber = new Date(millis);
        assertEquals(expectedFromNumber, StringConversions.toSqlDate(millis, null));

        // String in ISO‑8601 format should be parsed to java.sql.Date
        String isoDate = "2022-12-31";
        Date expectedFromString = Date.valueOf(isoDate);
        assertEquals(expectedFromString, StringConversions.toSqlDate(isoDate, null));

        // Fallback to Converter when type is not directly handled
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Date fallbackDate = new Date(111L);
        Mockito.when(mockConverter.convertIfNecessary(unknown, Date.class)).thenReturn(fallbackDate);

        assertSame(fallbackDate, StringConversions.toSqlDate(unknown, mockConverter));
        Mockito.verify(mockConverter).convertIfNecessary(unknown, Date.class);
    }
}
