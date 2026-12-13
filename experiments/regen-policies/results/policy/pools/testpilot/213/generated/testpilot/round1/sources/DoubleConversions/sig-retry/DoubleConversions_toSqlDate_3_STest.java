package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;
import java.util.Calendar;

/**
 * Tests for {@link DoubleConversions#toSqlDate(Object, Converter)}.
 */
public class DoubleConversions_toSqlDate_3_STest {

    @Test
    public void testToSqlDate() {
        // 1. Direct conversion from a Double (milliseconds since epoch)
        Double millis = 1625097600000.0; // 2021‑07‑01 00:00:00 UTC
        Date sqlDateFromDouble = DoubleConversions.toSqlDate(millis, null);
        assertNotNull("Conversion of Double should not be null", sqlDateFromDouble);
        assertEquals("SQL Date should be based on the long value of the Double",
                new Date(millis.longValue()), sqlDateFromDouble);

        // 2. Null source should yield null result
        assertNull("Null source must return null", DoubleConversions.toSqlDate(null, null));

        // 3. When the source is not a Double the method should delegate to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        java.util.Date utilDate = new java.util.Date(1000L); // 1970‑01‑01 00:00:01 UTC
        Date expectedSqlDate = new Date(utilDate.getTime());

        // Configure the mock to return the expected SQL Date for the given util.Date
        Mockito.when(mockConverter.convert(utilDate, Date.class)).thenReturn(expectedSqlDate);

        Date sqlDateFromConverter = DoubleConversions.toSqlDate(utilDate, mockConverter);
        assertSame("Result should be the object returned by the mock converter", expectedSqlDate, sqlDateFromConverter);
        Mockito.verify(mockConverter).convert(utilDate, Date.class);
    }
}
