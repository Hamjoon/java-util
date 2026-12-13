package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Tests for {@link NumberConversions#toSqlDate(Object, Converter)}.
 */
public class NumberConversions_toSqlDate_30_STest {

    @Test
    public void testToSqlDate() {
        // Create a mock Converter – the implementation under test does not use it for the
        // supplied inputs, but the method signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date → java.sql.Date
        java.util.Date utilDate = new java.util.Date(1622505600000L); // 2021‑06‑01 00:00:00 UTC
        Date sqlFromUtil = NumberConversions.toSqlDate(utilDate, mockConverter);
        assertEquals(new Date(1622505600000L), sqlFromUtil);

        // 2. java.time.LocalDate → java.sql.Date
        LocalDate localDate = LocalDate.of(2021, 6, 1);
        Date sqlFromLocal = NumberConversions.toSqlDate(localDate, mockConverter);
        assertEquals(Date.valueOf(localDate), sqlFromLocal);

        // 3. Long (epoch milliseconds) → java.sql.Date
        Long epochMillis = 1622505600000L;
        Date sqlFromLong = NumberConversions.toSqlDate(epochMillis, mockConverter);
        assertEquals(new Date(epochMillis), sqlFromLong);
    }
}
