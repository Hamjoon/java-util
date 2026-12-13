package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.sql.Date as SqlDate;

public class Converter_convertToLocalDate_16_STest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Direct LocalDate instance
        LocalDate expected = LocalDate.of(2021, 5, 20);
        assertEquals("Conversion of LocalDate should return equal value", expected,
                Converter.convertToLocalDate(expected));

        // 2. java.sql.Date instance
        SqlDate sqlDate = SqlDate.valueOf(expected);
        LocalDate fromSql = Converter.convertToLocalDate(sqlDate);
        assertEquals("Conversion from java.sql.Date should match expected LocalDate", expected, fromSql);

        // 3. java.util.Date instance
        Instant instant = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date utilDate = Date.from(instant);
        LocalDate fromUtil = Converter.convertToLocalDate(utilDate);
        assertEquals("Conversion from java.util.Date should match expected LocalDate", expected, fromUtil);

        // 4. String representation (ISO-8601)
        String isoString = "2021-05-20";
        LocalDate fromString = Converter.convertToLocalDate(isoString);
        assertEquals("Conversion from ISO-8601 String should match expected LocalDate", expected, fromString);

        // 5. Null input should return null
        assertNull("Conversion of null should return null", Converter.convertToLocalDate(null));
    }
}
