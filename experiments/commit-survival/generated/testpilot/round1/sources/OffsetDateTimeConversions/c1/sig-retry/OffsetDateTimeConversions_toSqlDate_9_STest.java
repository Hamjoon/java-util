package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Date;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link OffsetDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toSqlDate_9_STest {

    @Test
    public void testToSqlDate() {
        // 1️⃣ Convert an OffsetDateTime – the time part must be discarded, only the date stays.
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        Date sqlFromOdt = OffsetDateTimeConversions.toSqlDate(odt, null);
        assertEquals("2023-05-10", sqlFromOdt.toString());

        // 2️⃣ Convert a java.util.Date – the resulting java.sql.Date must represent the same day.
        // Use a real Converter instance so that the method can handle java.util.Date correctly.
        Converter converter = new Converter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.DECEMBER, 25, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();
        Date sqlFromUtil = OffsetDateTimeConversions.toSqlDate(utilDate, converter);
        assertEquals("2021-12-25", sqlFromUtil.toString());

        // 3️⃣ Pass an already‑a java.sql.Date – the method should return it unchanged.
        Date originalSqlDate = Date.valueOf("1999-01-01");
        Date sqlFromSql = OffsetDateTimeConversions.toSqlDate(originalSqlDate, null);
        assertSame("Method should return the same instance when given a java.sql.Date", originalSqlDate, sqlFromSql);
    }
}
