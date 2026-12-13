package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // -------------------------------------------------
        // Scenario 1: conversion of a LocalDateTime via a Converter
        // -------------------------------------------------
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        LocalDateTime sourceLdt = expectedZdt.toLocalDateTime();

        // Mock a Converter that knows how to turn the LocalDateTime into the expected ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion itself
        Mockito.when(mockConverter.convert(sourceLdt, ZonedDateTime.class)).thenReturn(expectedZdt);
        // The options used inside the conversion routine – must not be null
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        ZonedDateTime actualFromLdt = LocalDateTimeConversions.toZonedDateTime(sourceLdt, mockConverter);
        assertEquals("Converted ZonedDateTime should match the mock's return value", expectedZdt, actualFromLdt);
        // Verify that the converter was indeed used for this path
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceLdt, ZonedDateTime.class);

        // -------------------------------------------------
        // Scenario 2: input is already a ZonedDateTime – converter must not be consulted
        // -------------------------------------------------
        ZonedDateTime sourceZdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
        ZonedDateTime actualFromZdt = LocalDateTimeConversions.toZonedDateTime(sourceZdt, mockConverter);
        assertSame("When the source is already a ZonedDateTime the same instance should be returned", sourceZdt, actualFromZdt);
        // No further interactions with the mock after the first scenario
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
