package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_STest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1) Numeric conversion – a Long representing epoch milliseconds should
        //    be turned into a Date with the same instant.
        // -----------------------------------------------------------------
        Long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Date expectedFromLong = new Date(epochMillis);
        Date actualFromLong = NumberConversions.toDate(epochMillis, null);
        assertEquals("Long epoch should be converted to the correct Date", expectedFromLong, actualFromLong);

        // -----------------------------------------------------------------
        // 2) Non‑numeric conversion – when the source object is not a Number,
        //    the supplied Converter must be used.  We mock a Converter that
        //    knows how to turn a specific String into a Date.
        // -----------------------------------------------------------------
        String dateString = "2021-06-01T00:00:00Z";
        Date expectedFromString = new Date(epochMillis);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date actualFromString = NumberConversions.toDate(dateString, mockConverter);
        assertEquals("Converter should be invoked for non‑numeric input", expectedFromString, actualFromString);

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, Date.class);
    }
}
