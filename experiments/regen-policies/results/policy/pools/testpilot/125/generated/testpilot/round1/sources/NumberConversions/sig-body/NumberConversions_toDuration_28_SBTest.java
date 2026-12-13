package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDuration(Object, Converter)}.
 */
public class NumberConversions_toDuration_28_SBTest {

    @Test
    public void testToDuration() {
        // ----- Scenario 1: conversion via a supplied Converter -----
        // The Converter is asked to turn a String into a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);

        Duration fromString = NumberConversions.toDuration("123", mockConverter);
        assertEquals("Duration should be created from the long value returned by the Converter",
                     Duration.ofMillis(123L), fromString);

        // Verify that the mock was used exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // ----- Scenario 2: direct numeric input (no conversion needed) -----
        // When the input is already a Number, the Converter should not be invoked.
        Converter unusedConverter = Mockito.mock(Converter.class);
        Duration fromLong = NumberConversions.toDuration(456L, unusedConverter);
        assertEquals("Duration should be created directly from a Long argument",
                     Duration.ofMillis(456L), fromLong);

        // Ensure the converter was never called.
        Mockito.verifyZeroInteractions(unusedConverter);
    }
}
