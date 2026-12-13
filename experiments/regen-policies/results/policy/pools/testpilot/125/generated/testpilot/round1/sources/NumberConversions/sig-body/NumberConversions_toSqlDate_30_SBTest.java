package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link NumberConversions#toSqlDate(Object, Converter)}.
 */
public class NumberConversions_toSqlDate_30_SBTest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from java.util.Date (no Converter needed)
        // -----------------------------------------------------------------
        // Use a fixed instant: 2021‑06‑01T00:00:00Z  => 1622505600000L milliseconds
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1622505600000L);
        java.util.Date utilDate = cal.getTime();

        Date sqlDate = NumberConversions.toSqlDate(utilDate, null);
        assertNotNull("Resulting java.sql.Date must not be null", sqlDate);
        assertEquals("The sqlDate should contain the same epoch milliseconds as the source java.util.Date",
                utilDate.getTime(), sqlDate.getTime());

        // -----------------------------------------------------------------
        // 2) Conversion from a String using a mocked Converter
        // -----------------------------------------------------------------
        // The String represents the same epoch milliseconds as above.
        String epochString = "1622505600000";

        // Mock a Converter that knows how to turn the String into a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(epochString, Long.class)).thenReturn(1622505600000L);

        Date sqlDateFromString = NumberConversions.toSqlDate(epochString, mockConverter);
        assertNotNull("Resulting java.sql.Date from String must not be null", sqlDateFromString);
        assertEquals("The sqlDate created from a String should match the expected epoch milliseconds",
                1622505600000L, sqlDateFromString.getTime());

        // Verify that the mock was actually used.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(epochString, Long.class);
    }
}
