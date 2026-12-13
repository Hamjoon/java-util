package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toAtomicLong(Object, Converter)}.
 */
public class InstantConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // ----- Scenario 1: conversion delegated to a supplied Converter -----
        Object stringInput = "12345";
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock should return a Long when asked to convert the string.
        Mockito.when(mockConverter.convert(stringInput, Long.class)).thenReturn(12345L);

        AtomicLong atomicFromString = InstantConversions.toAtomicLong(stringInput, mockConverter);
        assertEquals("AtomicLong should contain the value returned by the mock converter",
                     12345L, atomicFromString.get());

        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, Long.class);

        // ----- Scenario 2: direct numeric input (no special conversion needed) -----
        // Even though the value is already a Long, the method still calls the converter,
        // so we mock it to simply echo the same value.
        Object longInput = 6789L;
        Converter echoConverter = Mockito.mock(Converter.class);
        Mockito.when(echoConverter.convert(longInput, Long.class)).thenReturn(6789L);

        AtomicLong atomicFromLong = InstantConversions.toAtomicLong(longInput, echoConverter);
        assertEquals("AtomicLong should contain the original long value",
                     6789L, atomicFromLong.get());

        Mockito.verify(echoConverter, Mockito.times(1)).convert(longInput, Long.class);
    }
}
