package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Calendar;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 */
public class DateConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from java.util.Date (should be handled internally)
        // -----------------------------------------------------------------
        java.util.Date utilDate = new java.util.Date(123_456_789L);
        Date sqlDateFromUtil = DateConversions.toSqlDate(utilDate, null);
        assertNotNull("Resulting java.sql.Date must not be null", sqlDateFromUtil);
        // java.sql.Date stores the same millisecond value as java.util.Date
        assertEquals("The epoch milliseconds must be preserved",
                utilDate.getTime(), sqlDateFromUtil.getTime());

        // -----------------------------------------------------------------
        // 2) Conversion via a supplied Converter (e.g., from a String)
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expectedSqlDate = Date.valueOf("2023-01-01");
        // Configure the mock to return the expected date when asked to convert the string
        Mockito.when(mockConverter.convert("2023-01-01", Date.class)).thenReturn(expectedSqlDate);

        Date sqlDateFromString = DateConversions.toSqlDate("2023-01-01", mockConverter);
        assertSame("The mock converter's result should be returned unchanged", expectedSqlDate, sqlDateFromString);
        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert("2023-01-01", Date.class);
    }
}
