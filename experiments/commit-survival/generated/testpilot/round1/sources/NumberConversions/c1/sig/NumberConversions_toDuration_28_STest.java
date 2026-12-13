package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toDuration_28_STest {

    @Test
    public void testToDuration() {
        // ----- Scenario 1: conversion delegated to a Converter for a String input -----
        Converter stringConverter = mock(Converter.class);
        Duration expectedFromString = Duration.ofMinutes(5);
        when(stringConverter.convert("PT5M", Duration.class)).thenReturn(expectedFromString);

        Duration actualFromString = NumberConversions.toDuration("PT5M", stringConverter);
        assertEquals("Converter should produce the expected Duration for a String input",
                     expectedFromString, actualFromString);
        verify(stringConverter, times(1)).convert("PT5M", Duration.class);
        verifyNoMoreInteractions(stringConverter);

        // ----- Scenario 2: input is already a Duration, no conversion should occur -----
        Converter dummyConverter = mock(Converter.class);
        Duration alreadyDuration = Duration.ofHours(2);

        Duration result = NumberConversions.toDuration(alreadyDuration, dummyConverter);
        assertEquals("When the input is already a Duration it should be returned unchanged",
                     alreadyDuration, result);
        verifyZeroInteractions(dummyConverter);
    }
}
