package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toZonedDateTime_4_STest {

    @Test
    public void testToZonedDateTime() {
        // ----- Scenario 1: conversion from LocalDate using the supplied Converter -----
        Converter converter = Mockito.mock(Converter.class);
        LocalDate localDate = LocalDate.of(2023, 5, 15);
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 5, 15, 0, 0),
                ZoneId.of("UTC")
        );

        // Mock the converter to return the expected ZonedDateTime when asked to convert the LocalDate.
        Mockito.when(converter.convert(localDate, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Invoke the method under test.
        ZonedDateTime actualFromLocalDate = LocalDateConversions.toZonedDateTime(localDate, converter);

        // Verify that the result is exactly the mocked ZonedDateTime.
        assertSame("The conversion should return the ZonedDateTime supplied by the Converter",
                expectedZdt, actualFromLocalDate);

        // ----- Scenario 2: input is already a ZonedDateTime (no conversion should occur) -----
        ZonedDateTime alreadyZoned = ZonedDateTime.now();

        // Reset interactions on the mock to ensure a clean slate for verification.
        Mockito.reset(converter);

        // Invoke the method with a ZonedDateTime instance.
        ZonedDateTime actualFromZoned = LocalDateConversions.toZonedDateTime(alreadyZoned, converter);

        // The method should return the same instance it received.
        assertSame("When the source object is already a ZonedDateTime it should be returned unchanged",
                alreadyZoned, actualFromZoned);

        // Verify that the converter was never called for this case.
        Mockito.verifyZeroInteractions(converter);
    }
}
