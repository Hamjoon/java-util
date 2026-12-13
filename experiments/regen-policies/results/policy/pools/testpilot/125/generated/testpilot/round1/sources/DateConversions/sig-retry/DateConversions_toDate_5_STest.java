package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toDate(Object, Converter)}.
 */
public class DateConversions_toDate_5_STest {

    @Test
    public void testToDate() throws Exception {
        // -----------------------------------------------------------------
        // 1. When the source object is already a java.util.Date the method
        //    should return an equal Date (the implementation may create a
        //    new instance).  We therefore check equality, not identity.
        // -----------------------------------------------------------------
        Date now = new Date();
        Date resultFromDate = DateConversions.toDate(now, null);
        assertEquals("When the source is a Date the returned value must be equal to the source", now, resultFromDate);

        // -----------------------------------------------------------------
        // 2. When the source is a String and a Converter is supplied, the
        //    method must delegate to the Converter and return the value it
        //    provides.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-01-01";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date expectedDate = sdf.parse(dateString);

        // Configure the mock to return the parsed date for the given string.
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedDate);

        Date resultFromString = DateConversions.toDate(dateString, mockConverter);
        assertEquals("Converter should supply the parsed Date", expectedDate, resultFromString);

        // -----------------------------------------------------------------
        // 3. If the Converter returns null, the toDate method must also return null.
        // -----------------------------------------------------------------
        String badString = "not-a-date";
        Mockito.when(mockConverter.convert(badString, Date.class)).thenReturn(null);

        Date resultFromBad = DateConversions.toDate(badString, mockConverter);
        assertNull("When the Converter returns null, toDate must return null", resultFromBad);
    }
}
