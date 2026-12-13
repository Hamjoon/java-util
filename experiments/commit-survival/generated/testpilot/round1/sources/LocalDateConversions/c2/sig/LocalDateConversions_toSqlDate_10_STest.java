package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.LocalDate;
import java.util.Date;
import java.sql.Date as SqlDate;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // --------------------------------------------------------------------
        // 1. Null input should return null
        // --------------------------------------------------------------------
        assertNull("Null source must produce null result", LocalDateConversions.toSqlDate(null, null));

        // --------------------------------------------------------------------
        // 2. java.time.LocalDate -> java.sql.Date conversion
        // --------------------------------------------------------------------
        LocalDate local = LocalDate.of(2023, 5, 17);
        SqlDate expectedSql = SqlDate.valueOf(local);
        SqlDate actualSql = LocalDateConversions.toSqlDate(local, Mockito.mock(Converter.class));
        assertEquals("LocalDate should be converted to equivalent java.sql.Date", expectedSql, actualSql);

        // --------------------------------------------------------------------
        // 3. java.sql.Date passed through unchanged
        // --------------------------------------------------------------------
        SqlDate originalSql = new SqlDate(System.currentTimeMillis());
        SqlDate passThrough = LocalDateConversions.toSqlDate(originalSql, Mockito.mock(Converter.class));
        assertSame("java.sql.Date should be returned unchanged", originalSql, passThrough);

        // --------------------------------------------------------------------
        // 4. java.util.Date -> java.sql.Date conversion (date part only)
        // --------------------------------------------------------------------
        Date utilDate = new Date(); // current instant
        SqlDate sqlFromUtil = LocalDateConversions.toSqlDate(utilDate, Mockito.mock(Converter.class));
        // java.sql.Date truncates the time component; compare only the day value
        assertThat("java.util.Date should be converted to java.sql.Date with same day",
                sqlFromUtil.toLocalDate(),
                is(utilDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()));
    }
}
