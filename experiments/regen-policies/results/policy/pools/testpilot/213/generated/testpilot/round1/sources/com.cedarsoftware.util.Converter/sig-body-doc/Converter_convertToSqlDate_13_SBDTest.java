package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.Date;
import java.sql.Date as SqlDate; // alias to avoid name clash

public class Converter_convertToSqlDate_13_SBDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull(Converter.convertToSqlDate(null));

        // java.util.Date conversion (epoch start)
        Date utilDate = new Date(0L);
        SqlDate sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals(new SqlDate(0L), sqlFromUtil);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        SqlDate sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals(SqlDate.valueOf(localDate), sqlFromLocal);

        // String conversion (ISO-8601 format)
        String dateString = "2022-12-31";
        SqlDate sqlFromString = Converter.convertToSqlDate(dateString);
        assertEquals(SqlDate.valueOf(dateString), sqlFromString);
    }
}
