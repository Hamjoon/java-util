package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange – a known epoch millisecond value
        long epochMillis = 1622548800000L; // 2021‑06‑01T00:00:00Z

        // A mock Converter – the method under test does not actually invoke any
        // Converter behaviour for the simple inputs we use, but the signature
        // requires a non‑null instance.
        Converter converter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1️⃣  Pass a Long – toLong should treat it as a numeric value.
        // -----------------------------------------------------------------
        Long fromLong = Long.valueOf(epochMillis);
        Date resultFromLong = LocalDateConversions.toDate(fromLong, converter);

        assertNotNull("Resulting Date must not be null", resultFromLong);
        assertEquals("Date time should match the long value supplied",
                epochMillis, resultFromLong.getTime());

        // -----------------------------------------------------------------
        // 2️⃣  Pass an existing java.util.Date – the conversion should produce
        //     a *new* Date instance with the same millisecond value.
        // -----------------------------------------------------------------
        Date inputDate = new Date(epochMillis);
        Date resultFromDate = LocalDateConversions.toDate(inputDate, converter);

        assertNotNull("Resulting Date must not be null", resultFromDate);
        assertEquals("Date time should be preserved", epochMillis, resultFromDate.getTime());
        assertNotSame("Result should be a new Date instance, not the original",
                inputDate, resultFromDate);
    }
}
