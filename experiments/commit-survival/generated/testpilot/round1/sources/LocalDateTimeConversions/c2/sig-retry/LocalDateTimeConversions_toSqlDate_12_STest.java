package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDateTime;
import java.sql.Date;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toSqlDate_12_STest {

    @Test
    public void testToSqlDate() {
        // Create a Converter instance to satisfy the method contract.
        Converter converter = new Converter();

        // 1. Convert a LocalDateTime – the time part should be discarded.
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 15, 30, 45);
        Date sqlDateFromLdt = LocalDateTimeConversions.toSqlDate(ldt, converter);
        assertNotNull("Result should not be null for a valid LocalDateTime", sqlDateFromLdt);
        assertEquals("The date part should match the LocalDateTime's date",
                Date.valueOf("2023-05-17"), sqlDateFromLdt);

        // 2. Convert a java.util.Date – the date component should be preserved.
        java.util.Date utilDate = new java.util.Date(0L); // epoch (1970‑01‑01T00:00:00Z)
        Date sqlDateFromUtil = LocalDateTimeConversions.toSqlDate(utilDate, converter);
        assertNotNull("Result should not be null for a valid java.util.Date", sqlDateFromUtil);
        assertEquals("The epoch date should be 1970‑01‑01",
                Date.valueOf("1970-01-01"), sqlDateFromUtil);

        // 3. Null input should yield null output.
        assertNull("Null input must return null", LocalDateTimeConversions.toSqlDate(null, converter));
    }
}
