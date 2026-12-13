package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_34_STest {

    @Test
    public void testToLocalDate() {
        // -------------------------------------------------
        // 1. Convert a LocalDateTime – the time part must be dropped.
        // -------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 10, 20, 30);
        LocalDate expected = LocalDate.of(2023, 1, 15);
        LocalDate fromLdt = NumberConversions.toLocalDate(ldt, null);
        assertEquals("LocalDateTime should be converted to its date component", expected, fromLdt);

        // -------------------------------------------------
        // 2. Convert a java.util.Date – the instant is interpreted in the
        //    system default zone and the date part is extracted.
        // -------------------------------------------------
        Instant instant = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date utilDate = Date.from(instant);
        LocalDate fromUtilDate = NumberConversions.toLocalDate(utilDate, null);
        assertEquals("java.util.Date should be converted to the correct LocalDate", expected, fromUtilDate);

        // -------------------------------------------------
        // 3. Convert a java.sql.Timestamp – behaves like java.util.Date.
        // -------------------------------------------------
        Timestamp sqlTimestamp = Timestamp.from(instant);
        LocalDate fromTimestamp = NumberConversions.toLocalDate(sqlTimestamp, null);
        assertEquals("java.sql.Timestamp should be converted to the correct LocalDate", expected, fromTimestamp);
    }
}
