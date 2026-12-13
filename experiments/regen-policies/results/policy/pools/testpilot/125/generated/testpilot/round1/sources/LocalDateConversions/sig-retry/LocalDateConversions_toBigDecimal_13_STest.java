package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LocalDateConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@code Converter} argument, which caused a
 * {@code NullPointerException} because the implementation unconditionally calls
 * {@code converter.getOptions()}.  The test now supplies a mock {@code Converter}
 * that returns an empty options map, allowing the method to execute without error.
 */
public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // ----- Scenario 1: conversion of a LocalDate -----
        LocalDate date = LocalDate.of(2020, 1, 15);
        BigDecimal expectedFromDate = BigDecimal.valueOf(date.toEpochDay());

        // Mock a Converter that simply returns an empty options map.
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverterForDate = (Converter<Object>) Mockito.mock(Converter.class);
        Mockito.when(mockConverterForDate.getOptions()).thenReturn(Collections.emptyMap());

        BigDecimal actualFromDate = LocalDateConversions.toBigDecimal(date, mockConverterForDate);
        assertEquals("LocalDate should be converted to its epoch day as BigDecimal",
                     expectedFromDate, actualFromDate);

        // ----- Scenario 2: conversion of a non‑LocalDate using a Converter -----
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = (Converter<Object>) Mockito.mock(Converter.class);
        // Stub getOptions() to avoid NPE.
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        Integer source = 42;
        BigDecimal converted = new BigDecimal("42");

        // define mock behaviour for the convert method
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(converted);

        BigDecimal actualFromConverter = LocalDateConversions.toBigDecimal(source, mockConverter);
        assertSame("When a Converter is supplied, its result should be returned directly",
                   converted, actualFromConverter);

        // verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigDecimal.class);
    }
}
