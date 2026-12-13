package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // ----- Scenario 1: conversion from a Year instance (converter should not be invoked) -----
        Converter mockConverter = mock(Converter.class);
        Year year1999 = Year.of(1999);

        AtomicInteger resultFromYear = YearConversions.toAtomicInteger(year1999, mockConverter);
        assertNotNull("Result should not be null", resultFromYear);
        assertEquals("AtomicInteger should contain the year value", 1999, resultFromYear.get());

        // Verify that the converter was never called for a Year input
        verifyNoInteractions(mockConverter);

        // ----- Scenario 2: direct Integer input, converter should not be invoked -----
        Converter unusedConverter = mock(Converter.class);
        AtomicInteger resultFromInt = YearConversions.toAtomicInteger(42, unusedConverter);
        assertNotNull("Result should not be null", resultFromInt);
        assertEquals("AtomicInteger should contain the original integer value", 42, resultFromInt.get());

        // Ensure the converter was never called for a direct Integer input
        verifyNoInteractions(unusedConverter);
    }
}
