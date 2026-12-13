package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toInstant_9_SBTest {

    @Test
    public void testToInstant() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date – should return the same instant as Date.toInstant()
        Date utilDate = new Date(1_620_000_000_000L); // arbitrary epoch millis
        Instant expectedUtilInstant = utilDate.toInstant();

        // Act
        Instant actualUtilInstant = DateConversions.toInstant(utilDate, mockConverter);

        // Assert
        assertEquals("Instant from java.util.Date should match Date.toInstant()", expectedUtilInstant, actualUtilInstant);

        // 2. java.sql.Date – should be converted via a new java.util.Date wrapper
        java.sql.Date sqlDate = new java.sql.Date(1_620_000_000_000L);
        Instant expectedSqlInstant = new Date(sqlDate.getTime()).toInstant();

        // Act
        Instant actualSqlInstant = DateConversions.toInstant(sqlDate, mockConverter);

        // Assert
        assertEquals("Instant from java.sql.Date should match wrapper java.util.Date instant", expectedSqlInstant, actualSqlInstant);

        // 3. null input – should return null (the implementation returns null for a null source)
        Instant nullResult = DateConversions.toInstant(null, mockConverter);
        assertNull("Converting a null date should return null", nullResult);
    }
}
