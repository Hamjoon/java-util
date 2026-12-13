package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;

/**
 * Tests for {@link DoubleConversions#toSqlDate(Object, Converter)}.
 */
public class DoubleConversions_toSqlDate_3_STest {

    @Test
    public void testToSqlDate() {
        // 1. Direct conversion from a Double representing epoch milliseconds.
        Double epochMillis = 1622505600000.0; // 2021‑06‑01 00:00:00 UTC
        java.util.Date expectedDate = new java.util.Date(epochMillis.longValue());
        java.util.Date actualDate = DoubleConversions.toSqlDate(epochMillis, null);
        assertEquals("The Date produced from a Double should match the expected epoch value",
                     expectedDate, actualDate);

        // 2. Null input should yield null output.
        assertNull("Passing null as the source object must return null",
                   DoubleConversions.toSqlDate(null, null));

        // 3. Non‑numeric input should be delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringInput = "2021-07-01";
        Date expectedFromConverter = Date.valueOf("2021-07-01"); // java.sql.Date
        Mockito.when(mockConverter.convert(stringInput, Date.class)).thenReturn(expectedFromConverter);

        java.util.Date actualFromConverter = DoubleConversions.toSqlDate(stringInput, mockConverter);
        assertEquals("When the source is not a Number, the Converter should be used",
                     expectedFromConverter, actualFromConverter);
    }
}
