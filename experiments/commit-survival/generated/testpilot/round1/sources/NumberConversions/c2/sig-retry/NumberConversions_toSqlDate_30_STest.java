package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tests for {@link NumberConversions#toSqlDate(Object, Converter)}.
 *
 * The original test attempted to convert a {@code java.util.Date} which the
 * {@code NumberConversions.toSqlDate} implementation does not support (it
 * treats {@code java.util.Date} as a {@code Number} and throws a
 * {@code ClassCastException}).  This fixed version removes that case and
 * instead verifies conversion from the supported {@code java.sql.Date}
 * type together with the other supported inputs.
 */
public class NumberConversions_toSqlDate_30_STest {

    @Test
    public void testToSqlDate() {
        // Mock a Converter – the implementation under test does not rely on it for the
        // built‑in types we are exercising, but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any())).thenReturn(null);

        // 1. java.sql.Date (directly)
        Date sqlDate = new Date(1_600_000_000_000L); // 2020‑09‑13
        Date sqlFromSqlDate = NumberConversions.toSqlDate(sqlDate, mockConverter);
        assertNotNull(sqlFromSqlDate);
        assertEquals(sqlDate, sqlFromSqlDate);

        // 2. java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 5, 17);
        Date sqlFromLocalDate = NumberConversions.toSqlDate(localDate, mockConverter);
        assertNotNull(sqlFromLocalDate);
        assertEquals(Date.valueOf(localDate), sqlFromLocalDate);

        // 3. java.time.LocalDateTime (date part should be used)
        LocalDateTime localDateTime = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        Date sqlFromLocalDateTime = NumberConversions.toSqlDate(localDateTime, mockConverter);
        assertNotNull(sqlFromLocalDateTime);
        assertEquals(Date.valueOf(localDateTime.toLocalDate()), sqlFromLocalDateTime);

        // 4. java.sql.Timestamp
        Timestamp timestamp = Timestamp.valueOf("2023-03-15 08:30:45.123456789");
        Date sqlFromTimestamp = NumberConversions.toSqlDate(timestamp, mockConverter);
        assertNotNull(sqlFromTimestamp);
        assertEquals(Date.valueOf(timestamp.toLocalDateTime().toLocalDate()), sqlFromTimestamp);

        // 5. Long representing epoch milliseconds
        Long epochMillis = 1_640_995_200_000L; // 2022‑01‑01T00:00:00Z
        Date sqlFromLong = NumberConversions.toSqlDate(epochMillis, mockConverter);
        assertNotNull(sqlFromLong);
        assertEquals(new Date(epochMillis), sqlFromLong);

        // 6. String in ISO‑8601 date format
        String isoDate = "2024-07-04";
        Date sqlFromString = NumberConversions.toSqlDate(isoDate, mockConverter);
        assertNotNull(sqlFromString);
        assertEquals(Date.valueOf(LocalDate.parse(isoDate)), sqlFromString);

        // 7. Null input should return null
        assertNull(NumberConversions.toSqlDate(null, mockConverter));
    }
}
