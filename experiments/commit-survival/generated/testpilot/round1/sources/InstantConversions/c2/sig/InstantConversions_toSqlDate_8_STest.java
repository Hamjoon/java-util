package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;

/**
 * Tests for {@link InstantConversions#toSqlDate(Object, Converter)}.
 */
public class InstantConversions_toSqlDate_8_STest {

    @Test
    public void testToSqlDate() {
        // 1. Convert from java.time.Instant
        Instant instant = Instant.ofEpochMilli(1622505600000L); // 2021-06-01T00:00:00Z
        Date sqlFromInstant = InstantConversions.toSqlDate(instant, null);
        assertEquals(new Date(instant.toEpochMilli()), sqlFromInstant);

        // 2. Convert from java.util.Date
        java.util.Date utilDate = new java.util.Date(1622505600000L);
        Date sqlFromUtilDate = InstantConversions.toSqlDate(utilDate, null);
        assertEquals(new Date(utilDate.getTime()), sqlFromUtilDate);

        // 3. Convert from java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 6, 1);
        long expectedMillis = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Date sqlFromLocalDate = InstantConversions.toSqlDate(localDate, null);
        assertEquals(new Date(expectedMillis), sqlFromLocalDate);

        // 4. Convert from a String representation (ISO-8601 date)
        String dateString = "2021-06-01";
        Date sqlFromString = InstantConversions.toSqlDate(dateString, null);
        assertEquals(new Date(expectedMillis), sqlFromString);

        // 5. Verify delegation to the provided Converter for an unknown type
        Object unknown = new Object();
        Date delegatedResult = new Date(0);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Date.class)).thenReturn(delegatedResult);

        Date sqlFromUnknown = InstantConversions.toSqlDate(unknown, mockConverter);
        assertSame(delegatedResult, sqlFromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Date.class);
    }
}
