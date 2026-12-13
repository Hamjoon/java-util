package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Timestamp;
import java.sql.Date as SqlDate;

public class Converter_convertToLocalDate_16_SBTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Direct LocalDate instance should be returned unchanged
        LocalDate expected = LocalDate.of(2023, 3, 15);
        assertEquals(expected, Converter.convertToLocalDate(expected));

        // 2. java.util.Date should be converted to the same LocalDate (date part only)
        Date utilDate = Date.from(expected.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals(expected, Converter.convertToLocalDate(utilDate));

        // 3. java.sql.Date should be converted correctly
        SqlDate sqlDate = SqlDate.valueOf(expected);
        assertEquals(expected, Converter.convertToLocalDate(sqlDate));

        // 4. java.sql.Timestamp should be converted (time part ignored)
        Timestamp timestamp = Timestamp.valueOf(expected.atStartOfDay());
        assertEquals(expected, Converter.convertToLocalDate(timestamp));

        // 5. String in ISO-8601 format should be parsed to LocalDate
        assertEquals(expected, Converter.convertToLocalDate("2023-03-15"));

        // 6. Null input should return null
        assertNull(Converter.convertToLocalDate(null));
    }
}
