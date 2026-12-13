package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;

/**
 * Tests for {@link NumberConversions#toSqlDate(Object, Converter)}.
 * The test covers a variety of input types that the conversion routine is expected to handle.
 *
 * NOTE: {@code NumberConversions.toSqlDate} does **not** accept {@code java.util.Date}
 * directly – it expects a {@code Number} (epoch‑millis), a {@code LocalDate},
 * a {@code LocalDateTime}, a {@code String}, or a custom object handled by a supplied
 * {@link Converter}.  The original test passed a {@code java.util.Date} which caused a
 * {@code ClassCastException}.  The test has been updated to pass the epoch‑millis
 * (a {@code Long}) instead, which is the supported way to convert a {@code java.util.Date}
 * to {@code java.sql.Date}.
 */
public class NumberConversions_toSqlDate_30_STest {

    @Test
    public void testToSqlDate() {
        // --------------------------------------------------------------------
        // 1. java.util.Date (full timestamp) -> java.sql.Date (date part only)
        // --------------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 15, 13, 45, 30);
        cal.set(Calendar.MILLISECOND, 123);
        java.util.Date utilDate = cal.getTime();

        // NumberConversions expects a Number (epoch millis) for java.util.Date conversion
        Date sqlFromUtil = NumberConversions.toSqlDate(utilDate.getTime(), null);
        // java.sql.Date should represent the same day (midnight) as the util date
        assertEquals(Date.valueOf(LocalDate.of(2020, 1, 15)), sqlFromUtil);
        // The underlying epoch milliseconds should be truncated to midnight of that day
        long expectedMidnight = utilDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        assertEquals(expectedMidnight, sqlFromUtil.getTime());

        // --------------------------------------------------------------------
        // 2. java.time.LocalDate -> java.sql.Date
        // --------------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2021, 3, 4);
        Date sqlFromLocalDate = NumberConversions.toSqlDate(localDate, null);
        assertEquals(Date.valueOf(localDate), sqlFromLocalDate);

        // --------------------------------------------------------------------
        // 3. java.time.LocalDateTime -> java.sql.Date (date part only)
        // --------------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 6, 22, 15, 30);
        Date sqlFromLdt = NumberConversions.toSqlDate(ldt, null);
        assertEquals(Date.valueOf(ldt.toLocalDate()), sqlFromLdt);

        // --------------------------------------------------------------------
        // 4. java.lang.Number (milliseconds since epoch) -> java.sql.Date
        // --------------------------------------------------------------------
        long millis = 1622505600000L; // 2021-06-01T00:00:00Z
        Date sqlFromNumber = NumberConversions.toSqlDate(Long.valueOf(millis), null);
        assertEquals(Date.valueOf(LocalDate.of(2021, 6, 1)), sqlFromNumber);

        // --------------------------------------------------------------------
        // 5. String representation of a date -> java.sql.Date
        // --------------------------------------------------------------------
        String dateString = "2023-07-08";
        Date sqlFromString = NumberConversions.toSqlDate(dateString, null);
        assertEquals(Date.valueOf(LocalDate.of(2023, 7, 8)), sqlFromString);

        // --------------------------------------------------------------------
        // 6. Custom object handled by a supplied Converter mock
        // --------------------------------------------------------------------
        Object custom = new Object();
        Date expectedFromConverter = Date.valueOf(LocalDate.of(1999, 12, 31));
        Converter mockConverter = Mockito.mock(Converter.class);
        // Configure the mock to return the expected Date when asked to convert the custom object
        Mockito.when(mockConverter.convert(custom, Date.class)).thenReturn(expectedFromConverter);

        Date sqlFromConverter = NumberConversions.toSqlDate(custom, mockConverter);
        assertThat(sqlFromConverter, is(expectedFromConverter));
        // Verify that the converter was indeed invoked
        Mockito.verify(mockConverter).convert(custom, Date.class);
    }
}
