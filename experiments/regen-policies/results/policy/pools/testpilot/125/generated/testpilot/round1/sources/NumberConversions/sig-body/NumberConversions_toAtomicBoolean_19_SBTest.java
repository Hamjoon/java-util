package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicBoolean_19_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Mock a Converter that will be asked to convert the input to a Long.
        Converter mockConverter = mock(Converter.class);

        // ---- case 1: conversion yields 0 -> AtomicBoolean should be false ----
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(0L);
        AtomicBoolean resultZero = NumberConversions.toAtomicBoolean("any input", mockConverter);
        assertFalse("AtomicBoolean should be false when converted long is 0", resultZero.get());

        // ---- case 2: conversion yields a non‑zero value -> AtomicBoolean should be true ----
        // Reset the mock to return a different value for the next call.
        reset(mockConverter);
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(42L);
        AtomicBoolean resultNonZero = NumberConversions.toAtomicBoolean("any input", mockConverter);
        assertTrue("AtomicBoolean should be true when converted long is non‑zero", resultNonZero.get());

        // Verify that the converter was invoked exactly once per call.
        verify(mockConverter, times(1)).convert(any(), eq(Long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
