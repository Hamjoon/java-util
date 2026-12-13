package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.sql.Date;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // 1. Convert a java.time.LocalDate – should use Date.valueOf(LocalDate)
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        Date expectedFromLocal = Date.valueOf(localDate);
        Date actualFromLocal = LocalDateConversions.toSqlDate(localDate, null);
        assertEquals("LocalDate should be converted to java.sql.Date via Date.valueOf()", expectedFromLocal, actualFromLocal);

        // 2. Pass an existing java.sql.Date – should be returned unchanged (same instance)
        Date sqlDate = new Date(System.currentTimeMillis());
        Date actualFromSql = LocalDateConversions.toSqlDate(sqlDate, null);
        assertSame("When a java.sql.Date is supplied it should be returned unchanged", sqlDate, actualFromSql);

        // 3. Pass a String that the Converter can handle – should delegate to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-01-15";
        // The mock is set up to return the same Date that would result from the string
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromLocal);

        Date actualFromString = LocalDateConversions.toSqlDate(dateString, mockConverter);
        assertEquals("String conversion should be delegated to the provided Converter", expectedFromLocal, actualFromString);
        Mockito.verify(mockConverter).convert(dateString, Date.class);
    }
}
