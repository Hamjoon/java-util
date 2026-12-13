package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LocalDateConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // -------------------------------------------------
        // 1. Convert a LocalDate (epoch day based) to AtomicLong
        // -------------------------------------------------
        LocalDate epochDate = LocalDate.of(1970, 1, 1); // epoch day = 0

        // Create a mock Converter that returns a non‑null ConverterOptions.
        // The conversion logic for LocalDate and Number does not use the
        // Converter itself, but it does call getOptions(), so we must stub it.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(new ConverterOptions());

        // Verify that no other interactions happen (the conversion should not
        // delegate to the mock for the supported source types).
        Mockito.verifyNoMoreInteractions(mockConverter);

        AtomicLong resultFromDate = LocalDateConversions.toAtomicLong(epochDate, mockConverter);
        assertNotNull("Result should not be null for a valid LocalDate", resultFromDate);
        assertEquals("AtomicLong value should equal the epoch day of the LocalDate",
                epochDate.toEpochDay(), resultFromDate.get());

        // -------------------------------------------------
        // 2. Convert a Number (Long) to AtomicLong
        // -------------------------------------------------
        Long number = 12345L;
        AtomicLong resultFromNumber = LocalDateConversions.toAtomicLong(number, mockConverter);
        assertNotNull("Result should not be null for a Long input", resultFromNumber);
        assertEquals("AtomicLong value should equal the Long value supplied",
                number.longValue(), resultFromNumber.get());

        // -------------------------------------------------
        // 3. Convert a null source – should return null
        // -------------------------------------------------
        AtomicLong resultFromNull = LocalDateConversions.toAtomicLong(null, mockConverter);
        assertNull("Result should be null when source object is null", resultFromNull);
    }
}
