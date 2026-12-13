package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.sql.SQLException;
import java.sql.Date as SqlDate; // alias to avoid name clash

public class StringConversions_toLocalDate_29_STest {

    @Test
    public void testToLocalDate() {
        // 1. Passing a LocalDate should return the same instance
        LocalDate original = LocalDate.of(2021, 5, 20);
        assertSame("LocalDate instance should be returned unchanged", original,
                StringConversions.toLocalDate(original, null));

        // 2. java.util.Date conversion (using system default zone)
        Date utilDate = new Date(1621516800000L); // 2021-05-20T00:00:00Z
        LocalDate expectedFromUtil = LocalDate.ofInstant(utilDate.toInstant(), ZoneId.systemDefault());
        assertEquals("java.util.Date should convert to correct LocalDate", expectedFromUtil,
                StringConversions.toLocalDate(utilDate, null));

        // 3. java.sql.Date conversion
        SqlDate sqlDate = SqlDate.valueOf("2022-01-15");
        LocalDate expectedFromSql = LocalDate.of(2022, 1, 15);
        assertEquals("java.sql.Date should convert to correct LocalDate", expectedFromSql,
                StringConversions.toLocalDate(sqlDate, null));

        // 4. String conversion (ISO‑8601 format)
        String isoString = "2023-08-15";
        LocalDate expectedFromString = LocalDate.of(2023, 8, 15);
        assertEquals("ISO‑8601 String should convert to correct LocalDate", expectedFromString,
                StringConversions.toLocalDate(isoString, null));

        // 5. Null input should yield null result
        assertNull("Null input should return null", StringConversions.toLocalDate(null, null));

        // 6. Unsupported type should throw IllegalArgumentException
        try {
            StringConversions.toLocalDate(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
