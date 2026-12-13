package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // ----- Scenario 1: conversion via a mocked Converter -----
        Converter mockConverter = mock(Converter.class);
        // Simulate conversion of a String year to an Integer
        when(mockConverter.convert("1999", Integer.class)).thenReturn(1999);

        AtomicInteger resultFromString = YearConversions.toAtomicInteger("1999", mockConverter);
        assertNotNull("Result should not be null", resultFromString);
        assertEquals("AtomicInteger should contain the converted value", 1999, resultFromString.get());

        // Verify that the mock was used exactly once with the expected arguments
        verify(mockConverter, times(1)).convert("1999", Integer.class);

        // ----- Scenario 2: direct Integer input, converter should not be invoked -----
        Converter unusedConverter = mock(Converter.class);
        AtomicInteger resultFromInt = YearConversions.toAtomicInteger(42, unusedConverter);
        assertNotNull("Result should not be null", resultFromInt);
        assertEquals("AtomicInteger should contain the original integer value", 42, resultFromInt.get());

        // Ensure the converter was never called for a direct Integer input
        verifyNoInteractions(unusedConverter);
    }
}
