package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a LocalDate – the converter should be
        //    ignored and the epoch‑day value returned.
        // -----------------------------------------------------------------
        LocalDate ld = LocalDate.of(2023, 3, 15);
        long expectedEpochDay = ld.toEpochDay();

        // a mock converter – it should never be called for a LocalDate input
        Converter mockConverter = Mockito.mock(Converter.class);

        long actualFromLocalDate = LocalDateConversions.toLong(ld, mockConverter);
        assertEquals("Epoch day from LocalDate should match", expectedEpochDay, actualFromLocalDate);
        // verify that the mock was not interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Conversion from a java.util.Date – the method should delegate to
        //    the supplied Converter to obtain a LocalDate, then return its
        //    epoch‑day value.
        // -----------------------------------------------------------------
        LocalDate targetDate = LocalDate.of(2020, 1, 1);
        long expectedFromDate = targetDate.toEpochDay();

        // Create a java.util.Date that represents the same instant as targetDate
        Date javaDate = Date.from(targetDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Configure the mock to return the expected LocalDate when asked
        Mockito.when(mockConverter.convert(javaDate, LocalDate.class)).thenReturn(targetDate);

        long actualFromDate = LocalDateConversions.toLong(javaDate, mockConverter);
        assertThat("Epoch day from java.util.Date should be derived via Converter",
                actualFromDate, is(expectedFromDate));

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(javaDate, LocalDate.class);
    }
}
