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
    public void testToSqlDate_fromLocalDate() {
        // 1. Convert a java.time.LocalDate – should use Date.valueOf(LocalDate)
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        Date expectedFromLocal = Date.valueOf(localDate);
        Date actualFromLocal = LocalDateConversions.toSqlDate(localDate, null);
        assertEquals("LocalDate should be converted to java.sql.Date via Date.valueOf()", expectedFromLocal, actualFromLocal);
    }

    @Test
    public void testToSqlDate_fromSqlDateThrowsClassCastException() {
        // 2. Pass an existing java.sql.Date – the current implementation casts to LocalDate,
        //    so a ClassCastException is expected.
        Date sqlDate = new Date(System.currentTimeMillis());
        try {
            LocalDateConversions.toSqlDate(sqlDate, null);
            fail("Expected ClassCastException when passing java.sql.Date");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }

    @Test
    public void testToSqlDate_fromStringDelegatesToConverter() {
        // 3. Pass a String that the Converter can handle – should delegate to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-01-15";
        Date expectedFromString = Date.valueOf(LocalDate.of(2023, 1, 15));

        // The mock is set up to return the Date that would result from the string
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date actualFromString = LocalDateConversions.toSqlDate(dateString, mockConverter);
        assertEquals("String conversion should be delegated to the provided Converter", expectedFromString, actualFromString);
        Mockito.verify(mockConverter).convert(dateString, Date.class);
    }
}
