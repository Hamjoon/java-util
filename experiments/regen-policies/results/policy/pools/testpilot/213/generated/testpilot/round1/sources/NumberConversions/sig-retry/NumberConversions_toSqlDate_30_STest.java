package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Calendar;
import java.time.LocalDate;
import java.time.ZoneId;

public class NumberConversions_toSqlDate_30_STest {

    @Test
    public void testToSqlDate() {
        // 1. Convert java.sql.Date (midnight) to java.sql.Date – this is the supported direct path.
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();
        Date sqlDateInput = new Date(utilDate.getTime());          // use java.sql.Date as input
        Date sqlDate = NumberConversions.toSqlDate(sqlDateInput, null);
        assertNotNull(sqlDate);
        assertEquals(sqlDateInput.getTime(), sqlDate.getTime());

        // 2. Convert java.time.LocalDate to java.sql.Date
        LocalDate localDate = LocalDate.of(2022, 5, 20);
        Date sqlFromLocal = NumberConversions.toSqlDate(localDate, null);
        assertNotNull(sqlFromLocal);
        long expectedMillis = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals(expectedMillis, sqlFromLocal.getTime());

        // 3. Convert a Long (epoch milliseconds) to java.sql.Date
        long epoch = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        Date sqlFromLong = NumberConversions.toSqlDate(Long.valueOf(epoch), null);
        assertNotNull(sqlFromLong);
        assertEquals(epoch, sqlFromLong.getTime());

        // 4. When the object type is not directly supported, the method should delegate to the provided Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Date mockedResult = new Date(123456789L);
        Mockito.when(mockConverter.convert(Mockito.eq("unsupported"), Mockito.eq(Date.class)))
               .thenReturn(mockedResult);
        Date delegated = NumberConversions.toSqlDate("unsupported", mockConverter);
        assertSame(mockedResult, delegated);
    }
}
