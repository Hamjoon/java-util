package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // ----- Scenario 1: conversion of AtomicBoolean true/false -----
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);

        // a mock Converter that should NOT be invoked for AtomicBoolean inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        Long trueResult = AtomicBooleanConversions.toLong(trueFlag, mockConverter);
        Long falseResult = AtomicBooleanConversions.toLong(falseFlag, mockConverter);

        assertThat("AtomicBoolean true should convert to 1L", trueResult, is(1L));
        assertThat("AtomicBoolean false should convert to 0L", falseResult, is(0L));

        // verify that the mock converter was never called for the AtomicBoolean cases
        // (verifyZeroInteractions is not available in the used Mockito version)
        Mockito.verifyNoInteractions(mockConverter);

        // ----- Scenario 2: non‑AtomicBoolean input should be delegated to the Converter -----
        String numericString = "12345";
        Long expectedLong = 12345L;

        // configure the mock to return the expected Long when asked to convert the string
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(expectedLong);

        Long delegatedResult = AtomicBooleanConversions.toLong(numericString, mockConverter);

        assertThat("Non‑AtomicBoolean input should be delegated to the Converter",
                delegatedResult, is(expectedLong));

        // verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(numericString, Long.class);
    }
}
