package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.util.Date as UtilDate;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Converter_convertToSqlDate_14_SBDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull(Converter.convertToSqlDate(null));

        // java.util.Date conversion (epoch start)
        UtilDate utilDate = new UtilDate(0L);
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals(new Date(0L), sqlFromUtil);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2021, 5, 20);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals(Date.valueOf(localDate), sqlFromLocal);

        // java.time.LocalDateTime conversion (date part only)
        LocalDateTime localDateTime = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        Date sqlFromLdt = Converter.convertToSqlDate(localDateTime);
        assertEquals(Date.valueOf(localDateTime.toLocalDate()), sqlFromLdt);

        // String conversion (ISO-8601 format)
        String dateString = "2020-02-29";
        Date sqlFromString = Converter.convertToSqlDate(dateString);
        assertEquals(Date.valueOf(LocalDate.parse(dateString)), sqlFromString);
    }
}
