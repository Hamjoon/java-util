package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.sql.Date;

/**
 * Tests for {@link InstantConversions#toSqlDate(Object, Converter)}.
 *
 * The current implementation of {@code InstantConversions.toSqlDate} only handles
 * {@link java.time.Instant} directly. All other source types are delegated to the
 * supplied {@link Converter}. This test reflects that contract.
 */
public class InstantConversions_toSqlDate_8_STest {

    @Test
    public void testToSqlDate_WithInstant() {
        // Direct conversion from java.time.Instant should succeed without delegation.
        Instant instant = Instant.ofEpochMilli(1622505600000L); // 2021-06-01T00:00:00Z
        Date sqlFromInstant = InstantConversions.toSqlDate(instant, null);
        assertEquals(new Date(instant.toEpochMilli()), sqlFromInstant);
    }

    @Test
    public void testToSqlDate_DelegatesForUnsupportedTypes() {
        // Prepare a mock Converter that will be used for all unsupported source types.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date
        java.util.Date utilDate = new java.util.Date(1622505600000L);
        Date expectedFromUtilDate = new Date(utilDate.getTime());
        Mockito.when(mockConverter.convert(utilDate, Date.class)).thenReturn(expectedFromUtilDate);
        Date sqlFromUtilDate = InstantConversions.toSqlDate(utilDate, mockConverter);
        assertSame(expectedFromUtilDate, sqlFromUtilDate);
        Mockito.verify(mockConverter).convert(utilDate, Date.class);

        // 2. java.time.LocalDate (converted via delegation)
        java.time.LocalDate localDate = java.time.LocalDate.of(2021, 6, 1);
        long expectedMillis = localDate.atStartOfDay(java.time.ZoneId.systemDefault())
                                      .toInstant().toEpochMilli();
        Date expectedFromLocalDate = new Date(expectedMillis);
        Mockito.when(mockConverter.convert(localDate, Date.class)).thenReturn(expectedFromLocalDate);
        Date sqlFromLocalDate = InstantConversions.toSqlDate(localDate, mockConverter);
        assertSame(expectedFromLocalDate, sqlFromLocalDate);
        Mockito.verify(mockConverter).convert(localDate, Date.class);

        // 3. String representation (ISO‑8601 date)
        String dateString = "2021-06-01";
        Date expectedFromString = new Date(expectedMillis);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);
        Date sqlFromString = InstantConversions.toSqlDate(dateString, mockConverter);
        assertSame(expectedFromString, sqlFromString);
        Mockito.verify(mockConverter).convert(dateString, Date.class);

        // 4. Completely unknown type
        Object unknown = new Object();
        Date delegatedResult = new Date(0);
        Mockito.when(mockConverter.convert(unknown, Date.class)).thenReturn(delegatedResult);
        Date sqlFromUnknown = InstantConversions.toSqlDate(unknown, mockConverter);
        assertSame(delegatedResult, sqlFromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Date.class);
    }
}
