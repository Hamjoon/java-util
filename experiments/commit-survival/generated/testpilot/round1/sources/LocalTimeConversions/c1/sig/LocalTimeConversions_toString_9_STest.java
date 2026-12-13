package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toString(Object, Converter)}.
 */
public class LocalTimeConversions_toString_9_STest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter that should not be used for LocalTime instances
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: conversion of a non‑null LocalTime
        LocalTime time = LocalTime.of(10, 15, 30);
        String result = LocalTimeConversions.toString(time, mockConverter);
        assertEquals("10:15:30", result);
        // The mock should have no interactions because the method handles LocalTime directly
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert: conversion of a null value should return null
        assertNull(LocalTimeConversions.toString(null, mockConverter));
    }
}
