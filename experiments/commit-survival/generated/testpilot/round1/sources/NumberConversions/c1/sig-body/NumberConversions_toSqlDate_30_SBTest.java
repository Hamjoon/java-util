package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Date as UtilDate;

public class NumberConversions_toSqlDate_30_SBTest {

    @Test
    public void testToSqlDate() {
        // 1. Convert a java.util.Date (milliseconds since epoch) to java.sql.Date
        UtilDate utilDate = new UtilDate(1622505600000L); // 2021‑06‑01 00:00:00 UTC
        Date sqlDateFromUtil = NumberConversions.toSqlDate(utilDate, null);
        assertEquals(new Date(1622505600000L), sqlDateFromUtil);

        // 2. Convert a Long representing milliseconds since epoch to java.sql.Date
        Long millis = 1622505600000L;
        Date sqlDateFromLong = NumberConversions.toSqlDate(millis, null);
        assertEquals(new Date(millis), sqlDateFromLong);

        // 3. Convert a String using a mocked Converter that returns the expected epoch millis
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("2021-06-01"), Mockito.eq(Long.class)))
               .thenReturn(1622505600000L);
        Date sqlDateFromString = NumberConversions.toSqlDate("2021-06-01", mockConverter);
        assertEquals(new Date(1622505600000L), sqlDateFromString);
    }
}
