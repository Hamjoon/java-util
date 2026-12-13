package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // ----- Scenario 1: conversion of a LocalDate -----
        LocalDate date = LocalDate.of(2020, 1, 15);
        BigDecimal expectedFromDate = BigDecimal.valueOf(date.toEpochDay());

        BigDecimal actualFromDate = LocalDateConversions.toBigDecimal(date, null);
        assertEquals("LocalDate should be converted to its epoch day as BigDecimal",
                     expectedFromDate, actualFromDate);

        // ----- Scenario 2: conversion of a non‑LocalDate using a Converter -----
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer source = 42;
        BigDecimal converted = new BigDecimal("42");

        // define mock behaviour
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(converted);

        BigDecimal actualFromConverter = LocalDateConversions.toBigDecimal(source, mockConverter);
        assertSame("When a Converter is supplied, its result should be returned directly",
                   converted, actualFromConverter);

        // verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigDecimal.class);
    }
}
