package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Tests for {@link TimestampConversions#toSqlDate(Object, Converter)}.
 */
public class TimestampConversions_toSqlDate_9_STest {

    @Test
    public void testToSqlDate() {
        // 1. Direct conversion from java.sql.Timestamp (the method expects a Timestamp)
        // Use a fixed epoch millisecond value that corresponds to 2021‑09‑01 00:00:00 UTC
        long fixedMillis = 1630454400000L;
        Timestamp sqlTimestamp = new Timestamp(fixedMillis);
        Date sqlDateFromTimestamp = TimestampConversions.toSqlDate(sqlTimestamp, null);
        assertNotNull("Result should not be null for java.sql.Timestamp input", sqlDateFromTimestamp);
        assertEquals("SQL Date should preserve the same millisecond value as the Timestamp",
                fixedMillis, sqlDateFromTimestamp.getTime());

        // 2. Direct conversion from java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 9, 1);
        Date expectedSqlDate = Date.valueOf(localDate);
        Date sqlDateFromLocal = TimestampConversions.toSqlDate(localDate, null);
        assertNotNull("Result should not be null for LocalDate input", sqlDateFromLocal);
        assertEquals("SQL Date should equal Date.valueOf(LocalDate)",
                expectedSqlDate, sqlDateFromLocal);

        // 3. Fallback conversion using a supplied Converter
        // Prepare a mock Converter that will be asked to convert an Integer to java.sql.Date
        Converter mockConverter = Mockito.mock(Converter.class);
        Date fallbackDate = Date.valueOf("2022-01-01");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Date.class)))
               .thenReturn(fallbackDate);

        Date sqlDateFromFallback = TimestampConversions.toSqlDate(Integer.valueOf(42), mockConverter);
        assertNotNull("Result should not be null when using a mock Converter", sqlDateFromFallback);
        assertThat("SQL Date should be the one returned by the mock Converter",
                sqlDateFromFallback, is(fallbackDate));

        // Verify that the mock Converter was indeed invoked with the correct target class
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(Integer.valueOf(42)), Mockito.eq(Date.class));
    }
}
