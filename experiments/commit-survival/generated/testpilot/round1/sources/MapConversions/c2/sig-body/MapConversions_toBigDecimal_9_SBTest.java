package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toBigDecimal_9_SBTest {

    @Test
    public void testToBigDecimal() {
        // ----- Scenario 1: conversion from a numeric String -----
        Converter stringConverter = mock(Converter.class);
        String numericString = "123.456";
        BigDecimal expectedFromString = new BigDecimal(numericString);
        // Mock the converter to return the expected BigDecimal when asked to convert the String
        when(stringConverter.convert(numericString, BigDecimal.class)).thenReturn(expectedFromString);

        BigDecimal actualFromString = MapConversions.toBigDecimal(numericString, stringConverter);
        assertEquals("Conversion from String should produce the expected BigDecimal", expectedFromString, actualFromString);
        // Verify that the converter was invoked exactly once with the correct arguments
        verify(stringConverter, times(1)).convert(numericString, BigDecimal.class);
        verifyNoMoreInteractions(stringConverter);

        // ----- Scenario 2: input is already a BigDecimal (no conversion needed) -----
        Converter bigDecimalConverter = mock(Converter.class);
        BigDecimal alreadyBigDecimal = new BigDecimal("789.01");

        BigDecimal actualFromBigDecimal = MapConversions.toBigDecimal(alreadyBigDecimal, bigDecimalConverter);
        assertEquals("When the input is already a BigDecimal it should be returned unchanged",
                     alreadyBigDecimal, actualFromBigDecimal);
        // No interaction with the converter should have occurred
        verifyZeroInteractions(bigDecimalConverter);
    }
}
