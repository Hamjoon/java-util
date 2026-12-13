package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import static org.mockito.Mockito.*;

public class DurationConversions_toBigInteger_4_STest {

    @Test
    public void testToBigInteger() {
        // ----- Scenario 1: direct conversion from a Number (no Converter interaction) -----
        Long longValue = 9876543210L;
        // Use a dummy mock – it should never be called for a Number input
        Converter mockConverter = mock(Converter.class);

        BigInteger resultFromNumber = DurationConversions.toBigInteger(longValue, mockConverter);
        assertEquals(BigInteger.valueOf(longValue), resultFromNumber);
        // Verify that the converter was not used
        verifyZeroInteractions(mockConverter);

        // ----- Scenario 2: conversion from an unsupported type – delegate to Converter -----
        Object unsupported = new Object(); // any object that DurationConversions cannot handle directly
        BigInteger expected = new BigInteger("12345678901234567890");

        // Configure the mock to return the expected value when asked to convert the unsupported object
        when(mockConverter.convert(unsupported, BigInteger.class)).thenReturn(expected);

        BigInteger resultFromUnsupported = DurationConversions.toBigInteger(unsupported, mockConverter);
        assertEquals(expected, resultFromUnsupported);
        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(unsupported, BigInteger.class);
    }
}
