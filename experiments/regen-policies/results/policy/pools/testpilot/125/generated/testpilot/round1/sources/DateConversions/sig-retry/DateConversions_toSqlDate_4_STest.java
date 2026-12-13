package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class DateConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // 1. null input should return null
        assertNull(DateConversions.toSqlDate(null, null));

        // 2. java.util.Date (epoch) → java.sql.Date
        java.util.Date utilDate = new java.util.Date(0L);
        Date sqlFromUtil = DateConversions.toSqlDate(utilDate, null);
        assertEquals(new Date(0L), sqlFromUtil);

        // 3. java.time.LocalDate → java.sql.Date
        LocalDate localDate = LocalDate.of(2023, 8, 15);
        Date sqlFromLocal = DateConversions.toSqlDate(localDate, null);
        assertEquals(Date.valueOf(localDate), sqlFromLocal);

        // 4. java.time.LocalDateTime → java.sql.Date (date part only)
        LocalDateTime localDateTime = LocalDateTime.of(2023, 8, 15, 12, 30, 45);
        Date sqlFromLdt = DateConversions.toSqlDate(localDateTime, null);
        assertEquals(Date.valueOf(localDateTime.toLocalDate()), sqlFromLdt);

        // 5. String in ISO‑8601 format → java.sql.Date
        String isoString = "2023-08-15";
        Date sqlFromString = DateConversions.toSqlDate(isoString, null);
        assertEquals(Date.valueOf(LocalDate.parse(isoString)), sqlFromString);

        // 6. Fallback to provided Converter for an unknown type
        Object unknown = new Object();
        Date expectedFallback = new Date(123456789L);
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Correct argument order: source object first, target class second
        Mockito.when(mockConverter.convert(unknown, Date.class)).thenReturn(expectedFallback);

        Date resultFallback = DateConversions.toSqlDate(unknown, mockConverter);
        assertSame("Converter should be used for unknown types", expectedFallback, resultFallback);
    }
}
