package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_STest {

    @Test
    public void testToDate_WithDateAndConverter() {
        // ----- 1. Date instance should be returned unchanged when a Converter is supplied -----
        Date now = new Date();

        @SuppressWarnings("unchecked")
        Converter<Date> mockConverter = Mockito.mock(Converter.class);
        // The mock simply returns the supplied Date instance
        Mockito.when(mockConverter.convert(now, Date.class)).thenReturn(now);

        Date resultFromDate = NumberConversions.toDate(now, mockConverter);
        assertSame("When a Date is supplied it should be returned unchanged via the Converter",
                   now, resultFromDate);

        // Verify that the mock was called exactly once
        Mockito.verify(mockConverter, Mockito.times(1)).convert(now, Date.class);
    }

    @Test
    public void testToDate_WithLong() {
        // ----- 2. Long value should be interpreted as epoch milliseconds -----
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date expectedFromLong = new Date(epochMillis);
        Date resultFromLong = NumberConversions.toDate(epochMillis, null);
        assertEquals("Long epoch milliseconds should be converted to the correct Date",
                     expectedFromLong, resultFromLong);
    }

    @Test
    public void testToDate_WithInteger() {
        // ----- 3. Integer value should also be interpreted as epoch milliseconds -----
        int epochInt = 1_600_000_000; // a reasonable small epoch value
        Date expectedFromInt = new Date(epochInt);
        Date resultFromInt = NumberConversions.toDate(epochInt, null);
        assertEquals("Integer epoch milliseconds should be converted to the correct Date",
                     expectedFromInt, resultFromInt);
    }

    @Test
    public void testToDate_WithNonNumericAndConverter() {
        // ----- 4. Non‑numeric input should be delegated to the supplied Converter -----
        String dateString = "2023-01-01T12:34:56Z";
        Date expectedFromString = new Date(1672576496000L); // the instant represented by the string

        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = Mockito.mock(Converter.class);
        // Configure the mock to return the expected Date when asked to convert the string
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date resultFromString = NumberConversions.toDate(dateString, mockConverter);
        assertSame("When a non‑numeric value is supplied, the Converter should be used",
                   expectedFromString, resultFromString);

        // Verify that the mock was indeed called once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, Date.class);
    }
}
